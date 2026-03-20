import os
from dotenv import load_dotenv
import oci
from src.repositories.bitacora import mark_as_downloaded

load_dotenv()

TENANCY_ID       = os.getenv("oracle.cloud.tenancy-id")
USER_ID          = os.getenv("oracle.cloud.user-id")
FINGERPRINT      = os.getenv("oracle.cloud.fingerprint")
PRIVATE_KEY_PATH = os.getenv("oracle.cloud.private-key-path")
REGION           = os.getenv("oracle.cloud.region")
BUCKET_NAME      = os.getenv("oracle.cloud.bucket-name")
NAMESPACE        = os.getenv("oracle.cloud.namespace")

def download_from_bucket(object_name: str, download_path: str) -> None:
    """
    Descarga un objeto de OCI Object Storage y muestra el progreso en %.
    """
    config = {
        "user":        USER_ID,
        "fingerprint": FINGERPRINT,
        "key_file":    PRIVATE_KEY_PATH,
        "tenancy":     TENANCY_ID,
        "region":      REGION,
    }
    client = oci.object_storage.ObjectStorageClient(config)
    # petición
    response = client.get_object(NAMESPACE, BUCKET_NAME, f"rocher/{object_name}.zip")
    # tamaño total (header 'Content-Length')
    total_bytes = int(response.headers.get("content-length", 0))

    os.makedirs(os.path.dirname(download_path), exist_ok=True)
    bytes_downloaded = 0

    with open(download_path, "wb") as f:
        for chunk in response.data.raw.stream(1024 * 1024, decode_content=False):
            f.write(chunk)
            bytes_downloaded += len(chunk)
            if total_bytes:
                porcentaje = bytes_downloaded / total_bytes * 100
                # \r para sobrescribir la línea y end="" para no hacer salto
                print(f"\rDescargando: {porcentaje:6.2f}%", end="")
    print("\n✅ Descarga completada.")

        # Después de la descarga, actualiza la bitácora
    mark_as_downloaded(object_name)
    print(f"✅ isDownloaded marcado para '{object_name}'.")
