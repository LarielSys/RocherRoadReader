from dataclasses import dataclass, field
from typing import List, Dict, Any, Optional

@dataclass
class ImageData:
    id: int
    uuid: str
    fileName: str
    filePath: str
    latitude: float
    longitude: float
    d00: float = 0.0
    d00_t: float = 0.0
    d10: float = 0.0
    d10_t: float = 0.0
    d20_width: float = 0.0
    d20_height: float = 0.0
    d40_width: float = 0.0
    d40_height: float = 0.0
    km_position: float = 0.0
    detections: List[Dict[str, Any]] = field(default_factory=list)
    annotated_image: Optional[str] = None
