"""
Detection utilities for running the damage detection model on images,
and annotating detections directly on the image.
"""
import os
import json
import cv2
import numpy as np
from ultralytics import YOLO


def run_damage_detection(
    image_path: str,
    model_path: str,
    conf_threshold: float = 0.25,
    device: str = None,
    annotate: bool = True,
    output_path: str = None
) -> dict:
    """
    Runs a YOLO-based damage detection model on a single image,
    optionally annotating and saving the image with detection overlays.

    Parameters:
    - image_path (str): Path to the image file.
    - model_path (str): Path to the YOLO model checkpoint (.pt).
    - conf_threshold (float): Minimum confidence threshold for detections.
    - device (str, optional): Device to run inference on (e.g., 'cpu', 'cuda:0').
      If None, the model will choose automatically.
    - annotate (bool): If True, draw boxes, labels, keypoints and masks on the image.
    - output_path (str, optional): If provided, save annotated image to this path.
      Otherwise, creates a file alongside the original with '_annotated' suffix.

    Returns:
    - dict: A JSON-serializable dict containing:
        - 'detections': list of detections with 'class', 'confidence', 'bbox'
        - 'annotated_image': path to the saved annotated image (if annotate=True and detections exist)
    """
    # Validate inputs
    if not os.path.isfile(image_path):
        raise FileNotFoundError(f"Image file not found: {image_path}")
    if not os.path.isfile(model_path):
        raise FileNotFoundError(f"Model checkpoint not found: {model_path}")

    # Load model
    model = YOLO(model_path)
    # Perform inference with predict
    results = model.predict(
        source=image_path,
        conf=conf_threshold,
        device=device,
        save=False,
        verbose=False
    )
    result = results[0]
    detections = []

    # Load image for annotation if needed
    if annotate:
        image = cv2.imread(image_path)
        if image is None:
            raise IOError(f"Failed to load image for annotation: {image_path}")

    # Iterate through detections
    for idx, (box, conf, cls) in enumerate(zip(
        result.boxes.xyxy.tolist(),
        result.boxes.conf.tolist(),
        result.boxes.cls.tolist()
    )):
        det = {
            "class": model.names[int(cls)],
            "confidence": float(conf),
            "bbox": {
                "xmin": float(box[0]),
                "ymin": float(box[1]),
                "xmax": float(box[2]),
                "ymax": float(box[3])
            }
        }
        detections.append(det)

        if annotate:
            xmin, ymin, xmax, ymax = map(int, box)
            # Draw bounding box
            cv2.rectangle(image, (xmin, ymin), (xmax, ymax), (0, 0, 255), 2)
            # Label text above box
            label = f"{det['class']} {det['confidence']:.2f}"
            cv2.putText(
                image,
                label,
                (xmin, max(ymin - 10, 0)),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.5,
                (0, 0, 255),
                2
            )
            """ # Draw keypoints if available
            if hasattr(result, 'keypoints') and result.keypoints is not None:
                kpts = result.keypoints.xy[idx]
                for x, y in kpts:
                    cv2.circle(image, (int(x), int(y)), 3, (0, 255, 0), -1)
            # Draw segmentation masks if available (e.g., cracks)
            if hasattr(result, 'masks') and result.masks is not None:
                mask_polygons = result.masks.xy[idx]
                for poly in mask_polygons:
                    pts = np.array(poly, dtype=np.int32)
                    cv2.polylines(image, [pts], True, (0, 255, 0), 2)
            """
    # Save annotated image only if detections exist
    annotated_image_path = None
    if annotate and detections:
        if output_path:
            annotated_image_path = output_path
        else:
            base, ext = os.path.splitext(image_path)
            annotated_image_path = f"{base}_annotated{ext}"
        cv2.imwrite(annotated_image_path, image)

    return {"detections": detections, "annotated_image": annotated_image_path}
