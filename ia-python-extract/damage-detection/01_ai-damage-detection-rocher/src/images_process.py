from datetime import datetime
import json
import os
import cv2
import numpy as np
from tqdm import tqdm

from src.utils import assign_kilometer_positions, create_images_data
from src.utils import crop_region_images, find_paths, create_images_data
from src.utils import find_txt_directories

from src.models.image_data import ImageData
from src.models.bitacora_carga import BitacoraCarga
from src.detection_utils import run_damage_detection_parallel
from src.repositories.bitacora import select_bitacora_carga_by_uuid
from src.utils_medidas import measure_cracks_full


def process_images_in_directory(
    uuid: str,
    downloads_dir: str
) -> None:
    """
    Procesa todas las imágenes en un directorio específico,

    Parameters:
    - directory (str): UUID or folder name under downloads_dir.
    - downloads_dir (str): Base path containing directory.
    - region_polygon (list of (x, y) tuples, optional): Polygon region to crop before detection.

    Raises:
    - NotADirectoryError: If the specified path is not a directory.
    """
    ## Prepara el path del directorio
    ## descargas/uuid
    directory = os.path.join(downloads_dir, uuid)
    if not os.path.isdir(directory):
        raise NotADirectoryError(f"No such directory: {directory}")

    ## Verifica si el UUID existe en la bitácora de carga
    ## descarga los atributos de la bitácora
    ## y obtiene el polígono de la región y ancho del carril
    bitacoraCarga = select_bitacora_carga_by_uuid(uuid)

    ## Establece el polígono de la región y ancho del carril
    region_polygon = bitacoraCarga.ia_poligon if bitacoraCarga else None
    ancho_carril = bitacoraCarga.ancho_carril if bitacoraCarga else None

    

    ## realiza una búsqueda recursiva dentro del directorio downloads_dir
    ## para encontrar los archivos .txt de índices y crea una lista
    ## con las rutas de las carpetas que contienen un txt
    print(f"Busca archivo txt de índices y carpeta de fotos en {directory}")
    list_txt_dirs = find_txt_directories(directory)
    print(f"Found {len(list_txt_dirs)} directories with index files.")

    ## Por cada directorio encontrado, procesa las imágenes
    print("Procesando directorios encontrados:")
    total = len(list_txt_dirs)
    for idx, txt_index_path in enumerate(list_txt_dirs, start=1):
        print(f"→ *** Procesando archivo {idx} de {total}: {txt_index_path}")
        procesar_directorio(uuid, txt_index_path, bitacoraCarga, region_polygon, ancho_carril, idx)

    ## Crea un archivo de índice JSON con los resultados de list_txt_dirs
    ## guarda en un json el id y la ruta
    json_output = [{"id": idx, "path": txt_index_path} for idx, txt_index_path in enumerate(list_txt_dirs, start=1)]
    json_file = os.path.join(directory, f"{uuid}_path_index.json")
    with open(json_file, "w") as f:
        json.dump(json_output, f, indent=4)

    print("Procesamiento de imágenes completado.")

    
    
def procesar_directorio(uuid, directory, 
                        bitacoraCarga, region_polygon, ancho_carril, idx)  -> None:
    
    ## Encuentra el archivo txt de índices
    ## y la carpeta que contiene las fotos    
    txt_index_path, photos_dir = find_paths(directory)
    print(f"Found index file: {txt_index_path}, \n photos directory: {photos_dir}")
    if not txt_index_path or not photos_dir:
        print(f"No valid index file or photos directory found in {directory}.")
        return
    
    ## Crea una lista de objetos ImageData
    ## a partir del archivo de índice txt y la carpeta de fotos
    ## Los objetos contienen el id autoincremental,
    ## coordenadas latitud y longitud, y la ruta del archivo de imagen
    ## y el UUID del tramo, en esta lista se van a guardar
    ## los resultados de las detecciones
    images_data = create_images_data(txt_index_path, photos_dir, uuid)
    if not images_data:
        print(f"No images found in {directory}.")
        return
    print(f"Found {len(images_data)} images in {directory}.")

    ## Marca el inicio del procesamiento
    print(f"Starting at {datetime.now()}")
    start_time = datetime.now()

    ## Crea un mapa de rutas de imágenes válidas
    ## y un diccionario para mapear rutas a objetos ImageData
    image_paths = []
    id_map = {}
    for img_data in images_data:
        img_path = os.path.join(photos_dir, img_data.fileName)
        if os.path.isfile(img_path):
            image_paths.append(img_path)
            id_map[img_path] = img_data
        else:
            print(f"Image file not found: {img_path}")

    if not image_paths:
        print("No valid images to process.")
        return

    
    #verifica si el archivo "{uuid}_{idx}_images_data.json" existe
    json_file = os.path.join(directory, f"{uuid}_{idx}_images_data.json")
    if not os.path.isfile(json_file):
        print(f"JSON file not found: {json_file}, starting damage detection...")

        # Region cropping if polygon provided
        print(f"Processing {len(image_paths)} images with region polygon: {region_polygon!r}")

        ## Recorta imágenes según el polígono de la región
        ## y obtiene las rutas de las imágenes recortadas
        ## y un mapa temporal de rutas originales a recortadas
        detect_paths, temp_map = crop_region_images(region_polygon, image_paths)
        print(f"Using {len(detect_paths)} images for detection after cropping.")

        print("Starting damage detection...")

        ## Detección de daños en paralelo
        ## usando el modelo especificado y los parámetros de configuración
        ## El resultado es un diccionario con las rutas de las imágenes
        ## y sus detecciones, además de la imagen anotada
        results = run_damage_detection_parallel(
            image_paths=detect_paths,
            model_path="src/iamodels/daka_rocher_model_v3.1.pt",
            conf_threshold=0.15,
            device="cuda:0",
            annotate=True,
            output_dir=None,
            max_workers=6
        )
        print("Damage detection completed.")        

        ## Asigna los resultados de las detecciones
        ## a los objetos ImageData correspondientes
        print("Assigning detection results to images...")
        for path_in, res in results.items():
            orig = temp_map.get(path_in, path_in)
            img_data = id_map[orig]
            img_data.detections = res.get("detections", [])
            img_data.annotated_image = res.get("annotated_image")

        # Cleanup temporary files
        # for tmp_path in temp_map:
        #    try:
        #        os.remove(tmp_path)
        #    except Exception:
        #        pass

        # Final timing
        end_time = datetime.now()
        duration = end_time - start_time
        print(f"Finished at {end_time}, duration: {duration}")

        # Remove from images_data those without detections
        # images_data = [img for img in images_data if img.detections]
        
    else:
        ## Si el archivo JSON ya existe, lo carga
        ## y no realiza la detección de daños nuevamente
        print(f"Using existing JSON file: {json_file}")
        with open(json_file, 'r') as f:
            images_data = [ImageData(**img) for img in json.load(f)]

    ## Procesa las medidas de las imágenes
    ## usando la función measure_cracks_full    
    if region_polygon:
        for img_data in images_data:
            try:
                # verifica si la imagen tiene detecciones
                if img_data.detections:
                    img_data = measure_cracks_full(img_data, region_polygon, ancho_carril)
            except Exception as e:
                print(f"Error processing aanotation at image {img_data.fileName}: {e}")

    ## Asigna posiciones kilométricas a las imágenes
    ## en base a las coordenadas latitud y longitud
    ## realizando un calculo de distancia entre puntos
    print("Assigning kilometer positions...")
    km_inicial = 0
    assign_kilometer_positions(images_data, km_inicial)

    ## Guarda los resultados en un archivo JSON
    ## con el nombre "{uuid}_{idx}_images_data.json"
    json_file = os.path.join(directory, f"{uuid}_{idx}_images_data.json")
    with open(json_file, 'w') as f:
        json.dump([img.__dict__ for img in images_data], f, indent=4)
    print(f"Images data saved to {json_file}")

    # Procesar etiquetas