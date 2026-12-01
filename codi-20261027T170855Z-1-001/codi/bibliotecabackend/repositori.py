from contextlib import closing
from datetime import date
import mysql.connector


def llistar_llibres(cn):
    with closing(cn.cursor(dictionary=True)) as cur:
        cur.execute("""
            SELECT l.id, l.titol, l.any_pub, l.disponibles, a.nom AS autor
              FROM llibre l
              JOIN autor a ON a.id = l.autor_id
             ORDER BY l.titol""")
        return cur.fetchall()


def cercar(cn, text):
    with closing(cn.cursor(dictionary=True)) as cur:
        cur.execute("""
            SELECT l.id, l.titol, l.any_pub, l.disponibles, a.nom AS autor
              FROM llibre l
              JOIN autor a ON a.id = l.autor_id
             WHERE l.titol LIKE %s""", (f"%{text}%",))
        return cur.fetchall()


def alta_soci(cn, nom, email):
    try:
        with closing(cn.cursor()) as cur:
            cur.execute("INSERT INTO soci (nom, email) VALUES (%s, %s)", (nom, email))
            cn.commit()
            return {"id": cur.lastrowid, "nom": nom, "email": email}
    except mysql.connector.IntegrityError as e:
        cn.rollback()
        if e.errno == 1062:
            raise ValueError(f"L'email '{email}' ja existeix")
        raise ValueError(f"Error d'integritat ({e.errno})")


def prestar(cn, soci_id, llibre_id):
    with closing(cn.cursor()) as cur:
        try:
            cur.execute("""
                UPDATE llibre SET disponibles = disponibles - 1
                 WHERE id = %s AND disponibles > 0""", (llibre_id,))
            if cur.rowcount == 0:
                raise ValueError("No queden exemplars disponibles d'aquest llibre")

            avui = date.today()
            cur.execute("""
                INSERT INTO prestec (soci_id, llibre_id, data_prestec)
                VALUES (%s, %s, %s)""", (soci_id, llibre_id, avui))
            prestec_id = cur.lastrowid
            cn.commit()
            return {
                "id": prestec_id,
                "soci_id": soci_id,
                "llibre_id": llibre_id,
                "data_prestec": str(avui),
            }
        except mysql.connector.Error as e:
            cn.rollback()
            raise ValueError(f"No s'ha pogut fer el prestec (errno {e.errno})")
        except ValueError:
            cn.rollback()
            raise


def retornar(cn, prestec_id):
    with closing(cn.cursor()) as cur:
        try:
            avui = date.today()
            cur.execute("""
                UPDATE prestec SET data_retorn = %s
                 WHERE id = %s AND data_retorn IS NULL""", (avui, prestec_id))
            if cur.rowcount == 0:
                raise ValueError("El prestec no existeix o ja esta retornat")

            cur.execute("""
                UPDATE llibre SET disponibles = disponibles + 1
                 WHERE id = (SELECT llibre_id FROM prestec WHERE id = %s)""", (prestec_id,))
            cn.commit()
            return {"id": prestec_id, "data_retorn": str(avui)}
        except mysql.connector.Error as e:
            cn.rollback()
            raise ValueError(f"No s'ha pogut retornar el prestec (errno {e.errno})")
        except ValueError:
            cn.rollback()
            raise
