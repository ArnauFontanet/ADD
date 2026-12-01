"""db.py - Com es connecta el backend a MySQL.

Les dades de connexio surten de variables d'entorn o del fitxer .env
d'aquesta carpeta (si existeix). Si no hi son, valors de classe:
alumne / 123456 a localhost:3306, base de dades 'nba'.
"""
import os
from pathlib import Path

import mysql.connector


def _carregar_env() -> None:
    """Llegeix .env (CLAU=valor) sense dependre de python-dotenv."""
    fitxer = Path(__file__).with_name(".env")
    if not fitxer.exists():
        return
    for linia in fitxer.read_text(encoding="utf-8").splitlines():
        linia = linia.strip()
        if not linia or linia.startswith("#") or "=" not in linia:
            continue
        clau, valor = linia.split("=", 1)
        os.environ.setdefault(clau.strip(), valor.strip().strip('"').strip("'"))


_carregar_env()

CONFIG = {
    "host": os.getenv("MYSQL_HOST", "localhost"),
    "port": int(os.getenv("MYSQL_PORT", "3360")),
    "user": os.getenv("MYSQL_USER", "alumne"),
    "password": os.getenv("MYSQL_PASSWORD", "123456"),
    "database": os.getenv("MYSQL_DATABASE", "nba"),
    "charset": "utf8mb4",
    "connection_timeout": 5,
    "autocommit": False,
}


def connectar(amb_bd: bool = True):
    """Una connexio nova. Qui la crida l'ha de tancar.

    amb_bd=False connecta sense triar base de dades (per fer CREATE DATABASE).
    """
    config = dict(CONFIG)
    if not amb_bd:
        config.pop("database")
    return mysql.connector.connect(**config)
