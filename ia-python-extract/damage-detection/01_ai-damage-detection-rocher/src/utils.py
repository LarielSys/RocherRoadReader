"""
utils.py

Utility functions for file operations, including ZIP decompression with progress
and listing ZIP files in a directory.
"""
import os
import zipfile
import json
from datetime import datetime
from typing import List
import math
import cv2
import numpy as np
import glob

from src.models.image_data import ImageData 

try:
    from tqdm import tqdm
except ImportError:
    tqdm = None


def decompress_zip(zip_path: str, uuid: str, remove_after: bool = False) -> None:
    """
    Decompresses a ZIP file into a directory named after the provided UUID,
    displaying progress in the console.

    Parameters:
    - zip_path (str): Path to the ZIP file to decompress.
    - uuid (str): Name of the folder to create for extraction.
    - remove_after (bool): If True, deletes the ZIP file after extraction.

    Raises:
    - FileNotFoundError: If the specified ZIP file does not exist.
    - NotADirectoryError: If the destination directory cannot be created.
    """
    if not os.path.isfile(zip_path):
        raise FileNotFoundError(f"No such file: {zip_path}")

    base_dir = os.path.dirname(zip_path) or os.getcwd()
    target_dir = os.path.join(base_dir, uuid)

    os.makedirs(target_dir, exist_ok=True)

    with zipfile.ZipFile(zip_path, 'r') as zip_ref:
        members = zip_ref.infolist()
        total = len(members)

        if tqdm:
            with tqdm(total=total, unit='file', desc=f'Extracting {os.path.basename(zip_path)} to {uuid}') as pbar:
                for member in members:
                    zip_ref.extract(member, path=target_dir)
                    pbar.update(1)
        else:
            for idx, member in enumerate(members, start=1):
                zip_ref.extract(member, path=target_dir)
                percent = (idx / total) * 100
                print(f'Extracted {idx}/{total} ({percent:.2f}%)')

    if remove_after:
        os.remove(zip_path)


def find_zip_files(directory: str) -> list:
    """
    Returns a list of ZIP files in the given directory.

    Parameters:
    - directory (str): Path to the directory to search.

    Returns:
    - list of str: Paths to .zip files found in the directory.

    Raises:
    - NotADirectoryError: If the specified path is not a directory.
    """
    if not os.path.isdir(directory):
        raise NotADirectoryError(f"No such directory: {directory}")

    return [
        os.path.join(directory, f)
        for f in os.listdir(directory)
        if f.lower().endswith('.zip')
    ]

def find_directories(directory: str) -> list:
    # Retorna la lista de nombres de directorios dentro de un directorio dado.
    if not os.path.isdir(directory):
        raise NotADirectoryError(f"No such directory: {directory}")

    return [
        d
        for d in os.listdir(directory)
        if os.path.isdir(os.path.join(directory, d))
    ]

def find_paths(directory: str) -> str:
    """
    Busca recursivamente un archivo .txt y una carpeta de fotos dentro del directorio,
    retorna la ruta del archivo .txt y la ruta de la carpeta de fotos.
    """
    txt_path = ""
    photos_dir = ""
    for root, dirs, files in os.walk(directory):
        for file in files:
            if file.endswith('.txt'):
                txt_path = os.path.join(root, file)
            if file.endswith(('.jpg', '.jpeg', '.png')):
                photos_dir = os.path.join(root)
    return txt_path, photos_dir

def create_images_data(txt_path: str, images_path, uuid: str) -> list:

    """
    Crea una lista de images_data de clase ImagesData
    a partir de un archivo .txt y una carpeta de imágenes.
    el id es autoincremental, incluye las coordenadas latitud y longitud
    y la ruta del archivo de imagen.
    fileName
    """
    images_data = []
    with open(txt_path, 'r') as file:
        for line in file:
            # Elimina N, W, S, E de la línea
            line = line.replace('N', '').replace('W', '').replace('S', '').replace('E', '')

            # Convierte multiples \t en uno solo
            line = '\t'.join(line.split())           
            
            # Divide la línea en partes usando \t como separador
            parts = line.strip().split('\t')
            if len(parts) >= 3:
                
                name=parts[0]
                lat = float(parts[2])
                lon = float(parts[3])

                image_path = os.path.join(images_path, f"{name}.jpg")
                images_data.append(ImageData(
                    id=len(images_data) + 1,
                    fileName=name+".jpg",
                    latitude=lat,
                    longitude=lon,
                    filePath=image_path,
                    uuid=uuid
                ))
    return images_data


def procesar_etiquetas(filePath: str) -> None:
    """
    Procesa las etiquetas de un archivo de texto y las guarda en la base de datos.
    """
    with open(filePath, 'r') as file:
        for line in file:
            # Procesar cada línea del archivo
            parts = line.strip().split(',')
            if len(parts) >= 2:
                uuid = parts[0]
                etiquetas = parts[1:]
                # Guardar en la base de datos
                guardar_etiquetas(uuid, etiquetas)


from typing import List, Dict, Tuple, Union
import os
import json
import cv2
import numpy as np
from tqdm import tqdm

def crop_region_images(
    region_polygon: Union[str, dict, list],
    image_paths: List[str]
) -> Tuple[List[str], Dict[str, str]]:
    """
    Recorta la región definida por un polígono de las imágenes y devuelve:
      - detect_paths: lista de rutas a usar para detección (recortes existentes o nuevos)
      - temp_map: dict que mapea cada ruta de recorte a la ruta original

    Parámetros:
    - region_polygon: JSON string, dict con 'points' o lista de puntos [{'x':..,'y':..},...]
    - image_paths: lista de rutas a imágenes originales
    """
    # parsear JSON si es string
    if isinstance(region_polygon, str):
        try:
            region_polygon = json.loads(region_polygon)
        except json.JSONDecodeError as e:
            raise ValueError(f"No se pudo parsear region_polygon JSON: {e}")

    # extraer puntos
    if isinstance(region_polygon, dict) and "points" in region_polygon:
        pts_list = [(pt["x"], pt["y"]) for pt in region_polygon["points"]]
    elif isinstance(region_polygon, list):
        pts_list = [(pt["x"], pt["y"]) for pt in region_polygon]
    else:
        raise ValueError("region_polygon inválido: debe ser JSON/string, dict con 'points' o lista de puntos")

    detect_paths: List[str] = list(image_paths)
    temp_map: Dict[str, str] = {}

    if pts_list:
        detect_paths = []
        pts = np.array([pts_list], dtype=np.int32)

        for orig_path in tqdm(image_paths, desc="Cropping region", unit="img"):
            base, ext = os.path.splitext(orig_path)
            tmp_path = f"{base}_region{ext}"

            # reutilizar recorte existente
            if os.path.exists(tmp_path):
                detect_paths.append(tmp_path)
                temp_map[tmp_path] = orig_path
                continue

            img = cv2.imread(orig_path)
            if img is None:
                continue

            # crear máscara y recortar
            mask = np.zeros(img.shape[:2], dtype=np.uint8)
            cv2.fillPoly(mask, pts, 255)
            cropped = cv2.bitwise_and(img, img, mask=mask)
            x, y, w, h = cv2.boundingRect(pts.reshape(-1, 2))
            cropped = cropped[y:y+h, x:x+w]

            cv2.imwrite(tmp_path, cropped)
            detect_paths.append(tmp_path)
            temp_map[tmp_path] = orig_path

    return detect_paths, temp_map



def assign_kilometer_positions(
    images: List[ImageData],
    km_start: float
) -> None:
    """
    Asigna a cada ImageData su posición en kilómetros, redondeada a 3 decimales.
    El primer elemento recibe km_start, y a partir de ahí se acumula la distancia
    Haversine entre coordenadas sucesivas.
    """
    def haversine(lat1, lon1, lat2, lon2) -> float:
        R = 6371.0  # km
        φ1, φ2 = math.radians(lat1), math.radians(lat2)
        Δφ = math.radians(lat2 - lat1)
        Δλ = math.radians(lon2 - lon1)
        a = math.sin(Δφ/2)**2 + math.cos(φ1) * math.cos(φ2) * math.sin(Δλ/2)**2
        c = 2 * math.atan2(math.sqrt(a), math.sqrt(1 - a))
        return R * c

    if not images:
        return

    # Primer punto = km de partida, redondeado
    images[0].km_position = round(km_start, 3)
    total_dist = 0.0
    prev = images[0]

    # Recorremos desde el segundo elemento
    for current in images[1:]:
        d = haversine(
            prev.latitude, prev.longitude,
            current.latitude, current.longitude
        )
        total_dist += d
        # Asignamos km_position redondeado a 3 decimales
        current.km_position = round(km_start + total_dist, 3)
        prev = current

def find_txt_directories(downloads_dir: str) -> List[str]:
    """
    Busca recursivamente todas las carpetas bajo `downloads_dir` que contienen
    al menos un archivo .txt, usando glob con '**'.

    :param downloads_dir: Ruta base donde iniciar la búsqueda.
    :return: Lista ordenada de rutas únicas de directorios con archivos .txt.
    """
    pattern = os.path.join(downloads_dir, "**", "*.txt")
    # glob devuelve la lista de todos los .txt encontrados en cualquier subdirectorio
    txt_paths = glob.glob(pattern, recursive=True)
    # extraemos el directorio de cada archivo y eliminamos duplicados con un set
    dirs = { os.path.dirname(p) for p in txt_paths }
    return sorted(dirs)