"""
Detection utilities optimized for GPU inference on RTX devices,
batching, model caching, parallel processing, and image annotation.
"""
import os
import json
import cv2
import numpy as np
from ultralytics import YOLO
from functools import lru_cache
import torch
from concurrent.futures import ThreadPoolExecutor, as_completed
from typing import List, Dict, Any

@lru_cache(maxsize=1)
def load_model(model_path: str, device: str = "cuda:0") -> YOLO:
    """
    Load and cache the YOLO model for faster repeated inference.
    Applies model fusion and half-precision on CUDA devices.
    """
    model = YOLO(model_path)
    model.model.to(device)
    model.model.eval()
    try:
        model.model.fuse()
    except Exception:
        pass
    if device.startswith("cuda"):
        model.model.half()
    return model

def run_damage_detection(
    image_path: str,
    model_path: str,
    conf_threshold: float = 0.25,
    device: str = "cuda:0",
    annotate: bool = True,
    output_path: str = None
) -> Dict[str, Any]:
    """
    Runs damage detection for one image with GPU acceleration and optional annotation.
    """
    if not os.path.isfile(image_path):
        raise FileNotFoundError(f"Image not found: {image_path}")
    model = load_model(model_path, device)

    results = model.predict(
        source=image_path,
        conf=conf_threshold,
        device=device,
        save=False,
        verbose=False,
        half=True,
    )
    result = results[0]
    detections = []
    image = None
    if annotate:
        image = cv2.imread(image_path)
        if image is None:
            raise IOError(f"Cannot load image: {image_path}")

    for idx, (box, conf, cls) in enumerate(zip(
        result.boxes.xyxy.tolist(),
        result.boxes.conf.tolist(),
        result.boxes.cls.tolist()
    )):
        if conf < conf_threshold:
            continue
        xmin, ymin, xmax, ymax = map(int, box)
        det = {
            "class": model.names[int(cls)],
            "confidence": float(conf),
            "bbox": {"xmin": xmin, "ymin": ymin, "xmax": xmax, "ymax": ymax}
        }
        detections.append(det)

        if annotate:
            cv2.rectangle(image, (xmin, ymin), (xmax, ymax), (0, 0, 255), 2)
            cv2.putText(
                image, f"{det['class']} {det['confidence']:.2f}",
                (xmin, max(ymin - 10, 0)),
                cv2.FONT_HERSHEY_SIMPLEX, 0.5, (0, 0, 255), 2
            )
            if hasattr(result, 'masks') and result.masks is not None:
                for poly in result.masks.xy[idx]:
                    pts = np.array(poly, dtype=np.int32)
                    cv2.polylines(image, [pts], True, (0, 255, 0), 2)

    annotated_image = None
    if annotate and detections:
        annotated_image = output_path or f"{os.path.splitext(image_path)[0]}_annotated{os.path.splitext(image_path)[1]}"
        cv2.imwrite(annotated_image, image)
    
    # Imprime y finaliza con un retorno de carro
    print(f"Processed {image_path}: {len(detections)} detections", end='\r')

    return {"detections": detections, "annotated_image": annotated_image}

def run_damage_detection_parallel(
    image_paths: List[str],
    model_path: str,
    conf_threshold: float = 0.25,
    device: str = "cuda:0",
    annotate: bool = True,
    output_dir: str = None,
    max_workers: int = 5
) -> Dict[str, Any]:
    """
    Processes images in parallel using ThreadPoolExecutor.
    Returns a dict mapping each image to its results.
    """
    futures = {}
    results = {}
    with ThreadPoolExecutor(max_workers=max_workers) as executor:
        for img_path in image_paths:            
            futures[executor.submit(
                run_damage_detection,
                img_path,
                model_path,
                conf_threshold,
                device,
                annotate,
                None
            )] = img_path

        for future in as_completed(futures):
            img_path = futures[future]
            results[img_path] = future.result()

    return results
