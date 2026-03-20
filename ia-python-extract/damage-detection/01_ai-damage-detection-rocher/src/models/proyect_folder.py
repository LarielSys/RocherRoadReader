from dataclasses import dataclass

@dataclass
class ProyectFolder:
    id: int
    uuid: str
    idProyecto: int
    nombre_archivo: str
    total_fotos: int
    isDownloaded: bool = False
    poligon: str = None
