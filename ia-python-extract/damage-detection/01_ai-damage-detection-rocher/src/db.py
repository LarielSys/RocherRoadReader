import mariadb
from contextlib import contextmanager
from .config import DB_CONFIG

@contextmanager
def get_connection():
    conn = mariadb.connect(**DB_CONFIG)
    try:
        yield conn
    finally:
        conn.close()
