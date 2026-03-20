from typing import List
from src.db import get_connection
from src.models.proyect_folder import ProyectFolder


def listar_proyect_folders() -> List[ProyectFolder]:
    sql = """
    SELECT
      b.id        AS id,
      b.uuid      AS uuid,
      b.id_proyecto           AS idProyecto,
      b.nombre_archivo        AS nombre_archivo,
      b.total_fotos           AS total_fotos,
      b.isDownloaded         AS isDownloaded
    FROM proyectos AS p
    JOIN bitacora_carga AS b
      ON b.id_proyecto = p.id
    WHERE p.ia_analisis_completado = FALSE
    AND b.isDownloaded = FALSE
    ORDER BY p.id DESC;
    """
    with get_connection() as conn:
        cur = conn.cursor()
        cur.execute(sql)
        return [
            ProyectFolder(
                id=row[0],
                uuid=row[1],
                idProyecto=row[2],
                nombre_archivo=row[3],
                total_fotos=row[4],
                isDownloaded=row[5]
            )
            for row in cur.fetchall()
        ]


def actualizar_estado_proyecto(id_proyecto, nuevo_estado):
    sql = "UPDATE proyectos SET ia_analisis_completado = ? WHERE id = ?"
    with get_connection() as conn:
        cur = conn.cursor()
        cur.execute(sql, (nuevo_estado, id_proyecto))
        conn.commit()

from typing import List
from src.db import get_connection
from src.models.bitacora_carga import BitacoraCarga

def update_bitacora_carga(bitacora: BitacoraCarga) -> None:
    sql = """
    UPDATE bitacora_carga
    SET
      uuid = %s,
      porcentaje = %s,
      total_fotos = %s,
      total_lineas = %s,
      fecha_carga_finalizada = %s,
      fecha_subida = %s,
      id_client = %s,
      id_proyecto = %s,
      tamanio_bytes = %s,
      tamanio_subido = %s,
      carpeta = %s,
      comentarios = %s,
      extension = %s,
      modulo_origen = %s,
      multipart_upload_id = %s,
      nombre_archivo = %s,
      ruta = %s,
      tipo_mime = %s,
      estatus = %s,
      isDownloaded = %s
    WHERE id = %s;
    """
    params = (
        bitacora.uuid,
        bitacora.porcentaje,
        bitacora.total_fotos,
        bitacora.total_lineas,
        bitacora.fecha_carga_finalizada,
        bitacora.fecha_subida,
        bitacora.id_client,
        bitacora.id_proyecto,
        bitacora.tamanio_bytes,
        bitacora.tamanio_subido,
        bitacora.carpeta,
        bitacora.comentarios,
        bitacora.extension,
        bitacora.modulo_origen,
        bitacora.multipart_upload_id,
        bitacora.nombre_archivo,
        bitacora.ruta,
        bitacora.tipo_mime,
        bitacora.estatus,
        int(bitacora.isDownloaded or 0),
        bitacora.id
    )
    with get_connection() as conn:
        cur = conn.cursor()
        cur.execute(sql, params)
        conn.commit()

def select_bitacora_carga_by_uuid(uuid: str) -> BitacoraCarga:
    sql = "SELECT * FROM bitacora_carga WHERE uuid = %s;"
    with get_connection() as conn:
        cur = conn.cursor()
        cur.execute(sql, (uuid,))
        row = cur.fetchone()
        if row:
            return BitacoraCarga(
                id=row[0],
                uuid=row[1],
                porcentaje=row[2],
                total_fotos=row[3],
                total_lineas=row[4],
                fecha_carga_finalizada=row[5],
                fecha_subida=row[6],
                id_client=row[7],
                id_proyecto=row[8],
                tamanio_bytes=row[9],
                tamanio_subido=row[10],
                carpeta=row[11],
                comentarios=row[12],
                extension=row[13],
                modulo_origen=row[14],
                multipart_upload_id=row[15],
                nombre_archivo=row[16],
                ruta=row[17],
                tipo_mime=row[18],
                estatus=row[19],
                isDownloaded=bool(row[20]),
                ia_poligon=row[21],
                ancho_carril=row[22]
            )
        return None

def mark_as_downloaded(uuid: str) -> None:
    """
    Marca isDownloaded=1 en la fila cuyo nombre_archivo coincide.
    """
    sql = "UPDATE bitacora_carga SET isDownloaded = 1 WHERE uuid = %s;"
    
    with get_connection() as conn:
        cur = conn.cursor()
        cur.execute(sql, (uuid,))
        conn.commit()