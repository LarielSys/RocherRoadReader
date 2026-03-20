import os
import math
import re
import uuid
from datetime import datetime
from openpyxl import Workbook
from openpyxl.styles import Font, Border, Side
from openpyxl.drawing.image import Image as XLImage
from PIL import Image as PILImage
from tqdm import tqdm
import mysql.connector
import pandas as pd

# === CONFIGURACIÓN GENERAL ===
DB_CONFIG = {
    "host": "localhost",
    "user": "root",
    "password": "12345",
    "database": "detecciones_db",
    "port": 3306
}

CUERPO = "CPO_A_F_III"
CARRIL = "ALTA"
INTERVALO_METROS = 20
AREA_TOTAL_M2 = 500
FILAS_EN_BLANCO_FINAL = 10
INCLUIR_VACIOS = True
LOG_FILE = "reporte_log.txt"
TEMP_DIR = "temp"

# === LIMPIAR LOG Y CREAR TEMP DIR ===
os.makedirs(TEMP_DIR, exist_ok=True)
with open(LOG_FILE, "w", encoding="utf-8") as log:
    log.write("=== LOG DE GENERACIÓN DE REPORTE ===\n\n")

# === CONEXIÓN A BD ===
conn = mysql.connector.connect(**DB_CONFIG)
query = f"""
SELECT id, km, km_reporte, latitud, longitud,
       class_name AS deterioro, alto, ancho, area, dest_path
FROM detecciones
WHERE cuerpo = '{CUERPO}'
  AND carril = '{CARRIL}'
  AND isActive = TRUE
  AND class_name in ('Grieta T','Cocodrilo','Bache','Grieta L')
ORDER BY km ASC;
"""
df = pd.read_sql(query, conn)
conn.close()

if df.empty:
    print("❌ No se encontraron registros para ese cuerpo/carril.")
    exit()

# === FUNCIONES AUXILIARES ===
def camel(text):
    t = text.strip().title()
    t = re.sub(r"\bT\b", "Transversal", t)
    t = re.sub(r"\bL\b", "Longitudinal", t)
    return t

df["deterioro_fmt"] = df["deterioro"].apply(camel)

km_min = math.floor(df["km"].min())
km_max = math.ceil(df["km"].max())

# === CREAR LIBRO EXCEL ===
wb = Workbook()

# ==========================================================
# 1️⃣ HOJA DE CADENAMIENTOS
# ==========================================================
ws1 = wb.active
ws1.title = "Cadenamientos"

# Fuente y bordes
font_default = Font(name="Arial", size=9)
border_thin = Border(
    left=Side(border_style="thin", color="000000"),
    right=Side(border_style="thin", color="000000"),
    top=Side(border_style="thin", color="000000"),
    bottom=Side(border_style="thin", color="000000")
)

headers = [
    "DEL KM", "AL KM", "DEL KM", "AL KM",
    "LATITUD INI", "LONGITUD INI",
    "LATITUD FIN", "LONGITUD FIN",
    "LONGITUD (m)", "ANCHO CARRIL (m)",
    "ANCHO ACOTAMIENTO (m)", "TIPO PAVIMENTO",
    "DETERIORO", "LONGITUD (m)", "ANCHO (m)",
    "ÁREA (m2)", "PORCENTAJE (%)", "GRAVEDAD", "OBSERVACIONES"
]
ws1.append(headers)

intervalos = list(range(int(km_min * 1000), int(km_max * 1000), INTERVALO_METROS))

for km_ini_m in tqdm(intervalos, desc="Generando cadenamientos", unit="tramo"):
    km_ini = km_ini_m / 1000
    km_fin = km_ini + INTERVALO_METROS / 1000
    subset = df[(df["km"] >= km_ini) & (df["km"] < km_fin)]

    if subset.empty and not INCLUIR_VACIOS:
        continue

    lat_ini = subset.iloc[0]["latitud"] if not subset.empty else None
    lon_ini = subset.iloc[0]["longitud"] if not subset.empty else None
    lat_fin = subset.iloc[-1]["latitud"] if not subset.empty else None
    lon_fin = subset.iloc[-1]["longitud"] if not subset.empty else None
    deterioros = ", ".join(sorted(set(subset["deterioro_fmt"]))) if not subset.empty else ""

    #total_alto = subset.loc[~subset["deterioro"].str.contains("Grieta T", case=False), "alto"].sum() if not subset.empty else 0
    #total_ancho = subset.loc[~subset["deterioro"].str.contains("Grieta L", case=False), "ancho"].sum() if not subset.empty else 0
    total_alto = subset["alto"].sum() if not subset.empty else 0
    total_ancho = subset["ancho"].sum() if not subset.empty else 0
    # total_ancho = min(total_ancho, 3.5)
    area = (total_alto * total_ancho) / 10000  # cm2 a m2
    porcentaje = (area / AREA_TOTAL_M2 * 100) if area > 0 else 0

    gravedad = ""
    # Alta si gravedad es mayor al 50%
    if porcentaje > 50:
        gravedad = "Alta"
    else:
        gravedad = "Media"

    ws1.append([
        f"{int(km_ini)}+{int((km_ini - int(km_ini))*1000):03d}",
        f"{int(km_fin)}+{int((km_fin - int(km_fin))*1000):03d}",
        f"{int(km_ini)}+{int((km_ini - int(km_ini))*1000):03d}",
        f"{int(km_fin)}+{int((km_fin - int(km_fin))*1000):03d}",
        lat_ini or "", lon_ini or "", lat_fin or "", lon_fin or "",
        INTERVALO_METROS, 3.50, 1.50, "Flexible",
        deterioros, total_alto/100, total_ancho/100, area, porcentaje, "", ""
    ])

# Aplicar fuente y bordes
for row in ws1.iter_rows(min_row=1, max_col=len(headers)):
    for cell in row:
        cell.font = font_default
        if cell.value not in (None, ""):
            cell.border = border_thin

# ==========================================================
# 2️⃣ HOJA DE FOTOGRAFÍAS
# ==========================================================
ws2 = wb.create_sheet("Fotografías")

TEMP_IMAGES = []

def insertar_imagen(ws, path, cell, log):
    if not os.path.exists(path):
        log.write(f"❌ Imagen no encontrada: {path}\n")
        return
    try:
        img = PILImage.open(path)
        w, h = img.size
        # Escalar al 50 %
        new_w = int(w * 0.5)
        new_h = int(h * 0.5)
        img = img.resize((new_w, new_h), PILImage.Resampling.LANCZOS)
        # Guardar en carpeta temp
        temp_name = f"{TEMP_DIR}/img_{uuid.uuid4().hex}.png"
        img.save(temp_name)
        TEMP_IMAGES.append(temp_name)

        xl_img = XLImage(temp_name)
        xl_img.anchor = cell
        ws.add_image(xl_img)
        log.write(f"✅ Imagen insertada: {path}\n")
    except Exception as e:
        log.write(f"⚠️ Error al procesar {path}: {e}\n")

row_ptr = 1
with open(LOG_FILE, "a", encoding="utf-8") as log:
    for i, row in enumerate(tqdm(df.itertuples(), total=len(df), desc="Insertando fotos"), 1):
        left_side = (i % 2) != 0
        base_col = 1 if left_side else 13  # A o M
        col = lambda n: chr(64 + base_col + n)

        ws2[f"{col(0)}{row_ptr}"] = "UBICACIÓN"
        ws2[f"{col(2)}{row_ptr}"] = row.km_reporte
        ws2[f"{col(6)}{row_ptr}"] = f"{row.latitud} N"
        ws2[f"{col(8)}{row_ptr}"] = f"{row.longitud} W"
        ws2[f"{col(0)}{row_ptr+1}"] = "DESCRIPCIÓN"
        ws2[f"{col(2)}{row_ptr+1}"] = row.deterioro_fmt

        for c in range(0, 10):
            ws2[f"{col(c)}{row_ptr}"].font = font_default
            ws2[f"{col(c)}{row_ptr+1}"].font = font_default

        insertar_imagen(ws2, row.dest_path, f"{col(0)}{row_ptr + 2}", log)

        if not left_side:
            row_ptr += 25

    row_ptr += FILAS_EN_BLANCO_FINAL
    log.write(f"\n🧾 Total de imágenes procesadas: {len(df)}\n")

# ==========================================================
# 3️⃣ HOJA DE ÍNDICE
# ==========================================================
ws3 = wb.create_sheet("Índice")
ws3.append(["ÍNDICE", "CADENAMIENTO", "N", "W", "DETERIORO"])
for i, row in enumerate(df.itertuples(), 1):
    ws3.append([i, row.km_reporte, f"{row.latitud}N", f"{row.longitud}W", row.deterioro_fmt])
for row in ws3.iter_rows():
    for cell in row:
        cell.font = font_default

# ==========================================================
# GUARDAR ARCHIVO
# ==========================================================
fecha_actual = datetime.now().strftime("%Y-%m-%d_%H-%M")
nombre_archivo = f"reporte_{CUERPO}_{CARRIL}_{fecha_actual}.xlsx"
wb.save(nombre_archivo)

# ==========================================================
# LIMPIAR TEMPORALES
# ==========================================================
for temp_path in TEMP_IMAGES:
    try:
        os.remove(temp_path)
    except Exception:
        pass

print(f"\n✅ Reporte generado: {nombre_archivo}")
print(f"🪶 Log guardado en: {LOG_FILE}")
