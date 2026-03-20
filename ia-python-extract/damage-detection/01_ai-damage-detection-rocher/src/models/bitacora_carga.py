from dataclasses import dataclass
from datetime import datetime
from typing import Optional

@dataclass
class BitacoraCarga:
    id: str
    uuid: str
    porcentaje: Optional[float] = None
    total_fotos: Optional[int] = None
    total_lineas: Optional[int] = None
    fecha_carga_finalizada: Optional[datetime] = None
    fecha_subida: Optional[datetime] = None
    id_client: Optional[int] = None
    id_proyecto: Optional[int] = None
    tamanio_bytes: Optional[int] = None
    tamanio_subido: Optional[int] = None
    carpeta: Optional[str] = None
    comentarios: Optional[str] = None
    extension: Optional[str] = None
    modulo_origen: Optional[str] = None
    multipart_upload_id: Optional[str] = None
    nombre_archivo: Optional[str] = None
    ruta: Optional[str] = None
    tipo_mime: Optional[str] = None
    estatus: Optional[str] = None
    isDownloaded: Optional[bool] = False
    ia_poligon: Optional[str] = None
    ancho_carril: Optional[str] = None
