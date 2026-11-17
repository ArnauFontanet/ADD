"""PR1 - Manteniment de socis.

    python arnau_fontanet_pr1_socis.py

Alta, modificacio i baixa de socis sobre la BD biblioteca.
"""
from contextlib import closing

import mysql.connector

from db import connectar


def alta_soci(cn, nom: str, email: str) -> int:
    """INSERT d'una fila. Retorna l'id nou o -1 si l'email ja existeix."""
    try:
        with closing(cn.cursor()) as cur:
            cur.execute("INSERT INTO soci (nom, email) VALUES (%s, %s)", (nom, email))
            cn.commit()
            return cur.lastrowid
    except mysql.connector.IntegrityError as e:
        cn.rollback()
        if e.errno == 1062:
            print(f"ERROR: l'email '{email}' ja existeix a la base de dades.")
        else:
            print(f"ERROR d'integritat: errno {e.errno} - {e.msg}")
        return -1


def canviar_nom(cn, soci_id: int, nou_nom: str) -> bool:
    """UPDATE. rowcount diu quantes files han canviat (0 = no existia)."""
    with closing(cn.cursor()) as cur:
        cur.execute("UPDATE soci SET nom = %s WHERE id = %s", (nou_nom, soci_id))
        cn.commit()
        return cur.rowcount == 1


def baixa_soci(cn, soci_id: int) -> bool:
    """DELETE. Si te prestecs, MySQL dona errno 1451 (clau forana)."""
    try:
        with closing(cn.cursor()) as cur:
            cur.execute("DELETE FROM soci WHERE id = %s", (soci_id,))
            cn.commit()
            return cur.rowcount == 1
    except mysql.connector.IntegrityError as e:
        cn.rollback() 
        if e.errno == 1451:
            print(f"ERROR: no es pot esborrar el soci {soci_id} perque te prestecs.")
        else:
            print(f"ERROR d'integritat: errno {e.errno} - {e.msg}")
        return False


if __name__ == "__main__":
    with closing(connectar()) as cn:

        # 1. Alta d'un soci nou
        nou = alta_soci(cn, "Pau Ferrer", "pau@exemple.cat")
        print("INSERT   -> nou soci amb id", nou)

        # 2. Alta amb email repetit (errno 1062)
        repetit = alta_soci(cn, "Pau Duplicat", "pau@exemple.cat")
        print("INSERT   -> resultat:", repetit, " (-1 = no s'ha inserit)")

        # 3. Canviar nom (existent i inexistent)
        print("UPDATE   -> soci canviat?", canviar_nom(cn, nou, "Pau Ferrer Gomez"))
        print("UPDATE   -> soci 999 existeix?", canviar_nom(cn, 999, "Fantasma"))

        # 4. Baixa d'un soci amb prestecs (errno 1451)
        baixa_soci(cn, 1)

        # Neteja: esborrem el soci de prova per deixar la BD com estava
        print("DELETE   -> soci esborrat?", baixa_soci(cn, nou))
