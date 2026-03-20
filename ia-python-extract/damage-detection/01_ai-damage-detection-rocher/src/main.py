import os
import sys
from src.repositories.bitacora import listar_proyect_folders, select_bitacora_carga_by_uuid
from src.services.oci_storage import download_from_bucket
from src.utils import decompress_zip, find_zip_files, find_directories
from src.images_process import process_images_in_directory

def main():

    downloads_dir = "../downloads/rocher"

    print("Inicia flujo de Auscultación de Tramos - AI")

    ## Encuentra la lista de folders de tramos pendientes
    ## y muestra sus UUIDs, consulta tabla proyectos y bitacora_carga
    ## WHERE p.ia_analisis_completado = FALSE AND b.isDownloaded = FALSE
    print("Encuentra UUIDs de tramos pendientes:")
    listaTramoFolders = listar_proyect_folders()

    for tramoFolder in listaTramoFolders:
        print("Tramo ID:", tramoFolder.idProyecto, "Tramo UUID:", tramoFolder.uuid,
              "total images: ", tramoFolder.total_fotos, "nombre_archivo:", tramoFolder.nombre_archivo)
    print("Total de tramos encontrados:", len(listaTramoFolders))

    ## Descarga los archivos de los tramos ZIP del Bucket
    ## y actualiza bitacora_carga como isDownloaded = TRUE
    ## para evitar descargar nuevamente
    print("Descargando archivos ZIP de tramos...")
    for tramoFolder in listaTramoFolders:
        if not tramoFolder.isDownloaded:
            download_path = f"{downloads_dir}/{tramoFolder.uuid}.zip"
            download_from_bucket(tramoFolder.uuid, download_path)
    print("***** Descargas completadas. *****")

    ## Descomprime los archivos ZIP descargados
    ## borra los archivos ZIP después de descomprimir
    ## el contenido del ZIP lo deposita en una carpeta con el mismo nombre del UUID
    print("Busca archivos ZIP descargados y los descomprime.")
    listaZips = find_zip_files(downloads_dir)
    for zipFile in listaZips:
        print(f"Descomprimiendo {zipFile}...")
        print(f"UUID: {os.path.splitext(os.path.basename(zipFile))[0]}")
        decompress_zip(zipFile, uuid=os.path.splitext(os.path.basename(zipFile))[0], remove_after=True)
    print("***** Descompresiones completadas. *****")

    ## Crea indice de UUIDs en base a las carpetas encontradas
    ## en la carpeta de descargas
    print("Creando índice de carpetas...")
    directories_index = find_directories(downloads_dir)
    print("Índice de carpetas creado:", directories_index)

    ## Inicia un bucle para cada carpeta encontrada
    ## y procesa las imágenes de cada carpeta
    ## dentro existe una validación para no procesar más de una vez 
    ## si el archivo JSON de resultados ya existe
    for uuid in directories_index:
        print(f"Procesando imágenes del UUID: {uuid}")
        process_images_in_directory(uuid, downloads_dir)

if __name__ == "__main__":
    main()
