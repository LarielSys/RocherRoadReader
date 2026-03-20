import math
import json
from typing import Any
import os
import cv2
import numpy as np
from skimage.morphology import skeletonize
from src.models.image_data import ImageData

def measure_cracks_full(
    image_data: ImageData,
    polygon: Any,
    phys_length_cm: float
) -> ImageData:
    """
    Mide grietas en ImageData usando detecciones, un polígono de escala y contraste real de píxeles,
    y genera una imagen anotada con los resultados.

    Parámetros:
    - image_data: objeto ImageData con detecciones cargadas.
    - polygon: puede ser:
        • JSON string de dict con 'points',
        • dict {"points":[{"x":..,"y":..},...]},
        • lista de puntos [{"x":..,"y":..},...].
    - phys_length_cm: longitud real (cm) correspondiente a la distancia máxima entre dos vértices del polígono.

    Retorna:
    - image_data actualizado con:
      • en cada det: width_cm, height_cm, length_cm,
        thickness_mean_cm y thickness_max_cm para D00/D10.
      • en image_data: d00, d00_t, d10, d10_t, d20_width, d20_height, d40_width, d40_height.
      • image_data.annotated_image: ruta a la imagen anotada con cuadro de texto.
    """
    # --- Validaciones y parseo ---
    if isinstance(polygon, str):
        try:
            polygon = json.loads(polygon)
        except json.JSONDecodeError as e:
            raise ValueError(f"No se pudo parsear polygon JSON: {e}")
    if isinstance(phys_length_cm, str):
        try:
            phys_length_cm = float(phys_length_cm)
        except ValueError:
            raise ValueError(f"phys_length_cm debe ser numérico, no se pudo convertir '{phys_length_cm}'")
    if isinstance(polygon, dict) and "points" in polygon:
        pts = polygon["points"]
    elif isinstance(polygon, list):
        pts = polygon
    else:
        raise ValueError("Polígono inválido: debe ser JSON/string, dict con 'points' o lista de puntos")
    for pt in pts:
        try:
            pt["x"] = float(pt.get("x", 0.0))
            pt["y"] = float(pt.get("y", 0.0))
        except (TypeError, ValueError):
            raise ValueError(f"Punto inválido, 'x' y 'y' deben ser numéricos: {pt}")

    # --- Calcular escala cm/píxel ---
    max_d = max(
        math.hypot(pts[i]["x"] - pts[j]["x"], pts[i]["y"] - pts[j]["y"])
        for i in range(len(pts)) for j in range(i+1, len(pts))
    )
    if max_d <= 0:
        raise ValueError("Polígono inválido: distancia máxima es cero o negativa.")
    scale = phys_length_cm / max_d

    # --- Cargar imagen (usar annotated_image) ---
    input_path = image_data.annotated_image
    img = cv2.imread(input_path)
    if img is None:
        raise FileNotFoundError(f"No se pudo leer la imagen en {input_path}")

    # --- Función de grosor ---
    def _measure_thickness(crop: np.ndarray) -> (float, float):
        gray = cv2.cvtColor(crop, cv2.COLOR_BGR2GRAY) if crop.ndim == 3 else crop
        _, bw = cv2.threshold(gray, 0, 255, cv2.THRESH_BINARY_INV | cv2.THRESH_OTSU)
        kernel = cv2.getStructuringElement(cv2.MORPH_RECT, (3,3))
        bw_clean = cv2.morphologyEx(bw, cv2.MORPH_OPEN, kernel, iterations=1)
        skel = skeletonize(bw_clean // 255).astype(np.uint8)
        dist = cv2.distanceTransform(bw_clean, cv2.DIST_L2, 5)
        pts_skel = np.where(skel > 0)
        if len(pts_skel[0]) == 0:
            return 0.0, 0.0
        loc_th = 2.0 * dist[pts_skel]
        return float(loc_th.mean()) * scale, float(loc_th.max()) * scale * 1.4

    # --- Procesar detecciones ---
    acc = {c: {"lengths": [], "thicks": []} for c in ("D00", "D10")}
    acc.update({c: {"widths": [], "heights": []} for c in ("D20", "D40")})
    for det in image_data.detections:
        bbox = det.get("bbox", {})
        x0, y0 = int(bbox.get("xmin",0)), int(bbox.get("ymin",0))
        x1, y1 = int(bbox.get("xmax",0)), int(bbox.get("ymax",0))
        w_pix, h_pix = x1 - x0, y1 - y0
        length_pix = math.hypot(w_pix, h_pix)
        w_cm, h_cm = w_pix * scale, h_pix * scale
        length_cm = length_pix * scale
        det.update({"width_cm": w_cm, "height_cm": h_cm, "length_cm": length_cm})
        cls = det.get("class")
        if cls in ("D00", "D10"):
            mean_th, max_th = _measure_thickness(img[y0:y1, x0:x1])
            det.update({"thickness_mean_cm": mean_th, "thickness_max_cm": max_th})
            acc[cls]["lengths"].append(length_cm)
            acc[cls]["thicks"].append(mean_th)
        else:
            det.update({"thickness_mean_cm": None, "thickness_max_cm": None})
            if cls in acc:
                acc[cls]["widths"].append(w_cm)
                acc[cls]["heights"].append(h_cm)

    # --- Resumen global ---
    if acc["D00"]["lengths"]:
        image_data.d00 = sum(acc["D00"]["lengths"])
        image_data.d00_t = sum(acc["D00"]["thicks"]) / len(acc["D00"]["thicks"])
    if acc["D10"]["lengths"]:
        image_data.d10 = sum(acc["D10"]["lengths"])
        image_data.d10_t = sum(acc["D10"]["thicks"]) / len(acc["D10"]["thicks"])
    if acc["D20"]["widths"]:
        image_data.d20_width = max(acc["D20"]["widths"])
        image_data.d20_height = max(acc["D20"]["heights"])
    if acc["D40"]["widths"]:
        image_data.d40_width = max(acc["D40"]["widths"])
        image_data.d40_height = max(acc["D40"]["heights"])

    # --- Anotar imagen con cuadro de texto (usar lat/lon) ---
    desc_map = {
        "D00": "Grietas longitudinales (paralelas al carril)",
        "D10": "Grietas transversales (perpendiculares al carril)",
        "D20": "Grietas en malla",
        "D40": "Baches (hoyos en la superficie)"
    }
    lines = []
    # Coordenadas desde latitud y longitud
    coords_str = f"({image_data.latitude:.6f}, {image_data.longitude:.6f})"
    lines.append("Coordenadas:")
    lines.append(coords_str)
    lines.append("Deterioros:")
    for det in image_data.detections:
        cls = det.get("class", "")
        desc = desc_map.get(cls, cls)
        length = det.get("length_cm") or 0.0
        width = det.get("width_cm") or 0.0
        thick = det.get("thickness_mean_cm") or 0.0
        #lines.append(f"{cls}: {desc}, L={length:.1f}cm, T={thick:.1f}cm")
        lines.append(f"{desc}, L={length:.1f}cm, W={width:.1f}cm, T={thick:.1f}cm")

    # --- Anotar imagen ---
    overlay = img.copy()
    font = cv2.FONT_HERSHEY_SIMPLEX
    font_scale = 0.5
    thickness_text = 1
    padding = 5
    text_sizes = [cv2.getTextSize(line, font, font_scale, thickness_text)[0] for line in lines]
    box_width = max(w for w,_ in text_sizes) + 2*padding
    box_height = sum(h for _,h in text_sizes) + (len(lines)-1)*padding + 2*padding
    cv2.rectangle(overlay, (0,0), (box_width, box_height), (0,0,0), -1)
    img = cv2.addWeighted(overlay, 0.6, img, 0.4, 0)
    for i, line in enumerate(lines):
        y = padding + sum(text_sizes[j][1] + padding for j in range(i+1)) - padding
        cv2.putText(img, line, (padding, y), font, font_scale, (255,255,255), thickness_text, cv2.LINE_AA)

    # Parámetros de compresión JPG:
    #   - cv2.IMWRITE_JPEG_QUALITY: calidad de 0–100 (100 ≃ sin pérdidas visibles)
    #   - cv2.IMWRITE_JPEG_OPTIMIZE: optimiza las tablas Huffman
    #   - cv2.IMWRITE_JPEG_PROGRESSIVE: genera JPEG progresivo
    params = [
        cv2.IMWRITE_JPEG_QUALITY, 50,
        cv2.IMWRITE_JPEG_OPTIMIZE, 1,
        cv2.IMWRITE_JPEG_PROGRESSIVE, 1
    ]
    # Guardar y actualizar annotated_image
    base, _ = os.path.splitext(input_path)
    out_path = f"{base}.jpg"
    cv2.imwrite(out_path, img, params=params)
    image_data.annotated_image = out_path

    print(f"Imagen anotada guardada en {out_path}", end='\r')

    return image_data
