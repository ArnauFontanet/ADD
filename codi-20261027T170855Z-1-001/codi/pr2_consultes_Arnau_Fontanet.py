from contextlib import closing
from db import connectar


def llibres_de_autor(cn, nom):
    # JOIN: necessitem el nom de l'autor que esta a taula autor
    with closing(cn.cursor(dictionary=True)) as cur:
        cur.execute("""
            SELECT l.id, l.titol, l.any_pub, l.disponibles
              FROM llibre l
              JOIN autor a ON a.id = l.autor_id
             WHERE a.nom LIKE %s""", (f"%{nom}%",))
        return cur.fetchall()


def socis_amb_retard(cn, dies):
    # JOIN: necessitem nom soci i titol llibre de taules separades
    with closing(cn.cursor(dictionary=True)) as cur:
        cur.execute("""
            SELECT s.nom AS soci, l.titol, p.data_prestec,
                   DATEDIFF(CURDATE(), p.data_prestec) AS dies_retard
              FROM prestec p
              JOIN soci   s ON s.id = p.soci_id
              JOIN llibre l ON l.id = p.llibre_id
             WHERE p.data_retorn IS NULL
               AND DATEDIFF(CURDATE(), p.data_prestec) > %s""", (dies,))
        return cur.fetchall()


def top_llibres(cn, n):
    # JOIN: necessitem el titol que esta a taula llibre
    with closing(cn.cursor(dictionary=True)) as cur:
        cur.execute("""
            SELECT l.titol, COUNT(p.id) AS total_prestecs
              FROM prestec p
              JOIN llibre l ON l.id = p.llibre_id
             GROUP BY l.id, l.titol
             ORDER BY total_prestecs DESC
             LIMIT %s""", (n,))
        return cur.fetchall()


def llibres_esgotats(cn):
    # JOIN: necessitem el nom de l'autor que esta a taula autor
    with closing(cn.cursor(dictionary=True)) as cur:
        cur.execute("""
            SELECT l.titol, l.any_pub, a.nom AS autor
              FROM llibre l
              JOIN autor a ON a.id = l.autor_id
             WHERE l.disponibles = 0""")
        return cur.fetchall()


if __name__ == "__main__":
    with closing(connectar()) as cn:

        print("--- Llibres de Asimov ---")
        for ll in llibres_de_autor(cn, "Asimov"):
            print(f"  {ll['titol']} ({ll['any_pub']})")

        print("\n--- Socis amb retard de mes de 30 dies ---")
        for s in socis_amb_retard(cn, 30):
            print(f"  {s['soci']} - {s['titol']} ({s['dies_retard']} dies)")

        print("\n--- Top 3 llibres mes prestats ---")
        for ll in top_llibres(cn, 3):
            print(f"  {ll['titol']} - {ll['total_prestecs']} prestecs")

        print("\n--- Llibres esgotats ---")
        for ll in llibres_esgotats(cn):
            print(f"  {ll['titol']} de {ll['autor']}")
