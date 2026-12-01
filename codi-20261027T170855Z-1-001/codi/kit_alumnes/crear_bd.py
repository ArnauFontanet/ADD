"""crear_bd.py - Crea la BD 'nba' de la hackato: taules, dades i procediment.

    python crear_bd.py          crea (o torna a l'estat inicial) la BD
    python crear_bd.py --sql    nomes escriu nba.sql, per si la voleu crear des del Workbench

Es pot tornar a executar sempre que vulgueu començar de zero.

    equip 1 ──< N jugador 1 ──< N estadistica N >── 1 partit
    equip 1 ──< N partit (com a local)    equip 1 ──< N partit (com a visitant)

Un equip te molts jugadors. Un partit enfronta DOS equips (local i visitant).
Cada fila d'estadistica diu que ha fet UN jugador en UN partit.
Un partit amb punts_local = NULL encara no s'ha jugat.

Les plantilles son aproximades (temporada 2025-26) i nomes hi ha el quintet
inicial de cada equip. Els Seattle SuperSonics tornen a la lliga... sense jugadors.
"""
import random
import sys
from contextlib import closing
from pathlib import Path

# ------------------------------------------------------------------ estructura

# L'ordre importa: primer les taules "mare", despres les que hi apunten.
TAULES = {
    "equip": """
        CREATE TABLE equip (
            id           INT AUTO_INCREMENT PRIMARY KEY,
            nom          VARCHAR(60) NOT NULL,
            ciutat       VARCHAR(60) NOT NULL,
            abreviatura  CHAR(3)     NOT NULL UNIQUE,
            conferencia  ENUM('Est', 'Oest') NOT NULL
        ) ENGINE=InnoDB""",
    "jugador": """
        CREATE TABLE jugador (
            id        INT AUTO_INCREMENT PRIMARY KEY,
            nom       VARCHAR(80) NOT NULL,
            dorsal    TINYINT UNSIGNED NOT NULL CHECK (dorsal <= 99),
            posicio   VARCHAR(20) NOT NULL,
            equip_id  INT NOT NULL,
            CONSTRAINT uq_jugador_dorsal UNIQUE (equip_id, dorsal),   -- un dorsal per equip
            CONSTRAINT fk_jugador_equip FOREIGN KEY (equip_id) REFERENCES equip(id)
        ) ENGINE=InnoDB""",
    "partit": """
        CREATE TABLE partit (
            id              INT AUTO_INCREMENT PRIMARY KEY,
            data            DATE NOT NULL,
            local_id        INT  NOT NULL,
            visitant_id     INT  NOT NULL,
            punts_local     SMALLINT NULL,      -- NULL = encara no s'ha jugat
            punts_visitant  SMALLINT NULL,
            CONSTRAINT ck_partit_equips CHECK (local_id <> visitant_id),
            CONSTRAINT fk_partit_local    FOREIGN KEY (local_id)    REFERENCES equip(id),
            CONSTRAINT fk_partit_visitant FOREIGN KEY (visitant_id) REFERENCES equip(id)
        ) ENGINE=InnoDB""",
    "estadistica": """
        CREATE TABLE estadistica (
            partit_id     INT NOT NULL,
            jugador_id    INT NOT NULL,
            punts         SMALLINT NOT NULL DEFAULT 0,
            rebots        SMALLINT NOT NULL DEFAULT 0,
            assistencies  SMALLINT NOT NULL DEFAULT 0,
            PRIMARY KEY (partit_id, jugador_id),                     -- un jugador, un cop per partit
            CONSTRAINT fk_estadistica_partit  FOREIGN KEY (partit_id)  REFERENCES partit(id),
            CONSTRAINT fk_estadistica_jugador FOREIGN KEY (jugador_id) REFERENCES jugador(id)
        ) ENGINE=InnoDB""",
}

# La classificacio la calcula MySQL. El backend nomes l'ha de cridar (nivell 4).
SP_CLASSIFICACIO = """
CREATE PROCEDURE sp_classificacio()
BEGIN
    SELECT c.* FROM (
        SELECT e.id AS equip_id, e.nom AS equip, e.abreviatura, e.conferencia,
               COUNT(p.id) AS jugats,
               COALESCE(SUM(CASE WHEN (p.local_id = e.id AND p.punts_local > p.punts_visitant)
                                   OR (p.visitant_id = e.id AND p.punts_visitant > p.punts_local)
                                 THEN 1 ELSE 0 END), 0) AS victories,
               COALESCE(SUM(CASE WHEN (p.local_id = e.id AND p.punts_local < p.punts_visitant)
                                   OR (p.visitant_id = e.id AND p.punts_visitant < p.punts_local)
                                 THEN 1 ELSE 0 END), 0) AS derrotes,
               COALESCE(SUM(CASE WHEN p.local_id = e.id THEN p.punts_local ELSE p.punts_visitant END), 0) AS punts_favor,
               COALESCE(SUM(CASE WHEN p.local_id = e.id THEN p.punts_visitant ELSE p.punts_local END), 0) AS punts_contra
          FROM equip e
          LEFT JOIN partit p ON (p.local_id = e.id OR p.visitant_id = e.id)
                            AND p.punts_local IS NOT NULL
         GROUP BY e.id, e.nom, e.abreviatura, e.conferencia
    ) AS c
    ORDER BY c.victories DESC, c.derrotes ASC, c.punts_favor - c.punts_contra DESC, c.equip;
END"""

# ------------------------------------------------------------------ dades

EQUIPS = [  # (nom, ciutat, abreviatura, conferencia)
    ("Celtics", "Boston", "BOS", "Est"),
    ("Knicks", "Nova York", "NYK", "Est"),
    ("Cavaliers", "Cleveland", "CLE", "Est"),
    ("76ers", "Filadèlfia", "PHI", "Est"),
    ("Lakers", "Los Angeles", "LAL", "Oest"),
    ("Warriors", "San Francisco", "GSW", "Oest"),
    ("Nuggets", "Denver", "DEN", "Oest"),
    ("Thunder", "Oklahoma City", "OKC", "Oest"),
    ("SuperSonics", "Seattle", "SEA", "Oest"),     # sense jugadors: per veure el LEFT JOIN
]

# (nom, dorsal, posicio, equip, mitjanes de punts / rebots / assistencies)
# Les mitjanes nomes serveixen per inventar les estadistiques dels partits jugats.
JUGADORS = [
    ("Jayson Tatum", 0, "Aler", "BOS", (26, 8, 5)),
    ("Jaylen Brown", 7, "Escorta", "BOS", (24, 6, 4)),
    ("Derrick White", 9, "Base", "BOS", (16, 4, 5)),
    ("Payton Pritchard", 11, "Base", "BOS", (14, 4, 4)),
    ("Neemias Queta", 88, "Pivot", "BOS", (9, 8, 1)),
    ("Jalen Brunson", 11, "Base", "NYK", (26, 3, 7)),
    ("Karl-Anthony Towns", 32, "Pivot", "NYK", (24, 12, 3)),
    ("Mikal Bridges", 25, "Aler", "NYK", (17, 4, 4)),
    ("OG Anunoby", 8, "Aler", "NYK", (16, 5, 2)),
    ("Josh Hart", 3, "Escorta", "NYK", (12, 9, 6)),
    ("Donovan Mitchell", 45, "Escorta", "CLE", (26, 4, 5)),
    ("Darius Garland", 10, "Base", "CLE", (20, 3, 7)),
    ("Evan Mobley", 4, "Aler pivot", "CLE", (18, 9, 3)),
    ("Jarrett Allen", 31, "Pivot", "CLE", (13, 10, 2)),
    ("Max Strus", 1, "Aler", "CLE", (10, 4, 3)),
    ("Tyrese Maxey", 0, "Base", "PHI", (27, 4, 6)),
    ("Joel Embiid", 21, "Pivot", "PHI", (24, 8, 4)),
    ("Paul George", 8, "Aler", "PHI", (16, 5, 4)),
    ("VJ Edgecombe", 77, "Escorta", "PHI", (15, 5, 4)),
    ("Kelly Oubre Jr.", 9, "Aler", "PHI", (13, 5, 1)),
    ("Luka Dončić", 77, "Base", "LAL", (30, 8, 8)),
    ("LeBron James", 23, "Aler", "LAL", (22, 7, 8)),
    ("Austin Reaves", 15, "Escorta", "LAL", (21, 5, 6)),
    ("Rui Hachimura", 28, "Aler pivot", "LAL", (12, 4, 1)),
    ("Deandre Ayton", 5, "Pivot", "LAL", (14, 9, 1)),
    ("Stephen Curry", 30, "Base", "GSW", (27, 4, 5)),
    ("Jimmy Butler", 10, "Aler", "GSW", (19, 5, 5)),
    ("Draymond Green", 23, "Aler pivot", "GSW", (9, 7, 6)),
    ("Brandin Podziemski", 2, "Escorta", "GSW", (12, 5, 4)),
    ("Jonathan Kuminga", 0, "Aler", "GSW", (14, 5, 2)),
    ("Nikola Jokić", 15, "Pivot", "DEN", (29, 12, 10)),
    ("Jamal Murray", 27, "Base", "DEN", (22, 4, 6)),
    ("Aaron Gordon", 32, "Aler pivot", "DEN", (15, 5, 3)),
    ("Christian Braun", 0, "Escorta", "DEN", (14, 5, 3)),
    ("Cameron Johnson", 23, "Aler", "DEN", (15, 4, 2)),
    ("Shai Gilgeous-Alexander", 2, "Base", "OKC", (31, 5, 6)),
    ("Jalen Williams", 8, "Aler", "OKC", (20, 5, 5)),
    ("Chet Holmgren", 7, "Pivot", "OKC", (17, 8, 2)),
    ("Luguentz Dort", 5, "Escorta", "OKC", (10, 4, 2)),
    ("Isaiah Hartenstein", 55, "Pivot", "OKC", (10, 9, 3)),
]

PARTITS_JUGATS = [  # (data, local, visitant)
    ("2026-10-21", "OKC", "DEN"), ("2026-10-21", "LAL", "GSW"),
    ("2026-10-22", "BOS", "PHI"), ("2026-10-22", "NYK", "CLE"),
    ("2026-10-28", "DEN", "LAL"), ("2026-10-29", "GSW", "OKC"),
    ("2026-10-30", "PHI", "NYK"), ("2026-10-31", "CLE", "BOS"),
    ("2026-11-05", "LAL", "BOS"), ("2026-11-07", "NYK", "GSW"),
    ("2026-11-12", "DEN", "CLE"), ("2026-11-14", "PHI", "OKC"),
    ("2026-11-19", "BOS", "NYK"), ("2026-11-20", "GSW", "DEN"),
]

PARTITS_PENDENTS = [
    ("2026-11-27", "OKC", "LAL"), ("2026-11-28", "CLE", "PHI"),
    ("2026-12-02", "LAL", "NYK"), ("2026-12-04", "BOS", "GSW"),
    ("2026-12-09", "DEN", "PHI"), ("2026-12-11", "OKC", "CLE"),
    ("2026-12-16", "NYK", "DEN"), ("2026-12-18", "GSW", "BOS"),
]


def generar_dades():
    """Construeix les files de totes les taules. Sempre surten les mateixes (llavor fixa)."""
    atzar = random.Random(2026)
    id_equip = {abr: i for i, (_, _, abr, _) in enumerate(EQUIPS, start=1)}
    equips = [(nom, ciutat, abr, conf) for nom, ciutat, abr, conf in EQUIPS]
    jugadors = [(nom, dorsal, pos, id_equip[eq]) for nom, dorsal, pos, eq, _ in JUGADORS]
    plantilla = {abr: [] for abr in id_equip}
    for jid, (_, _, _, eq, mitjanes) in enumerate(JUGADORS, start=1):
        plantilla[eq].append((jid, mitjanes))

    partits, estadistiques = [], []
    for pid, (data, loc, vis) in enumerate(PARTITS_JUGATS, start=1):
        totals = {}
        files = {}
        for eq in (loc, vis):
            files[eq] = []
            for jid, (mp, mr, ma) in plantilla[eq]:
                # Nomes hi ha el quintet inicial: les mitjanes s'inflen una mica
                # perque el marcador d'equip s'assembli al d'un partit de veritat.
                punts = max(0, round(atzar.gauss(mp * 1.25, 6)))
                rebots = max(0, round(atzar.gauss(mr * 1.15, 2.5)))
                assist = max(0, round(atzar.gauss(ma * 1.15, 2)))
                files[eq].append([pid, jid, punts, rebots, assist])
            totals[eq] = sum(f[2] for f in files[eq])
        if totals[loc] == totals[vis]:          # a l'NBA no hi ha empats
            files[loc][0][2] += 2
            totals[loc] += 2
        estadistiques += [tuple(f) for eq in (loc, vis) for f in files[eq]]
        partits.append((data, id_equip[loc], id_equip[vis], totals[loc], totals[vis]))
    for data, loc, vis in PARTITS_PENDENTS:
        partits.append((data, id_equip[loc], id_equip[vis], None, None))
    return equips, jugadors, partits, estadistiques


INSERTS = {
    "equip": "INSERT INTO equip (nom, ciutat, abreviatura, conferencia) VALUES (%s, %s, %s, %s)",
    "jugador": "INSERT INTO jugador (nom, dorsal, posicio, equip_id) VALUES (%s, %s, %s, %s)",
    "partit": "INSERT INTO partit (data, local_id, visitant_id, punts_local, punts_visitant) VALUES (%s, %s, %s, %s, %s)",
    "estadistica": "INSERT INTO estadistica (partit_id, jugador_id, punts, rebots, assistencies) VALUES (%s, %s, %s, %s, %s)",
}

# ------------------------------------------------------------------ crear-la amb Python


def crear():
    import mysql.connector
    from db import CONFIG, connectar

    nom_bd = CONFIG["database"]
    with closing(connectar(amb_bd=False)) as cn, closing(cn.cursor()) as cur:
        cur.execute(f"CREATE DATABASE IF NOT EXISTS {nom_bd} "
                    "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
    print(f"1) BD '{nom_bd}' a punt")

    with closing(connectar()) as cn, closing(cn.cursor()) as cur:
        # Esborrar en ordre INVERS a les claus foranes.
        for taula in reversed(list(TAULES)):
            cur.execute(f"DROP TABLE IF EXISTS {taula}")
        for taula, ddl in TAULES.items():
            cur.execute(ddl)
        print("2) taules creades:", ", ".join(TAULES))

        for taula, files in zip(TAULES, generar_dades()):
            cur.executemany(INSERTS[taula], files)
        cn.commit()      # el DDL fa commit sol; els INSERT no
        print("3) dades inserides")

        cur.execute("DROP PROCEDURE IF EXISTS sp_classificacio")
        try:
            cur.execute(SP_CLASSIFICACIO)
            print("4) procediment sp_classificacio creat")
        except mysql.connector.Error as e:
            print(f"4) NO s'ha pogut crear sp_classificacio (errno {e.errno}): {e.msg}")
            print("   L'usuari necessita CREATE ROUTINE: mireu 00_admin.sql")

        print("\n--- Què hi ha a la BD ---")
        for taula in TAULES:
            cur.execute(f"SELECT COUNT(*) FROM {taula}")
            print(f"{taula:<12} {cur.fetchone()[0]:>4} files")


# ------------------------------------------------------------------ o escriure nba.sql


def valor_sql(v):
    if v is None:
        return "NULL"
    if isinstance(v, (int, float)):
        return str(v)
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"


def escriure_sql(fitxer: Path):
    linies = [
        "-- nba.sql - La BD de la hackato. Generat per crear_bd.py (no l'editeu a ma).",
        "-- Executeu-lo sencer al MySQL Workbench. Esborra i torna a crear les taules.",
        "",
        "SET NAMES utf8mb4;",
        "CREATE DATABASE IF NOT EXISTS nba CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;",
        "USE nba;",
        "",
        "DROP PROCEDURE IF EXISTS sp_classificacio;",
    ]
    linies += [f"DROP TABLE IF EXISTS {t};" for t in reversed(list(TAULES))]
    linies.append("")
    for ddl in TAULES.values():
        linies.append("\n".join(l[8:] if l.startswith(" " * 8) else l for l in ddl.strip("\n").splitlines()) + ";\n")
    for taula, files in zip(TAULES, generar_dades()):
        columnes = INSERTS[taula].split("(", 1)[1].split(")", 1)[0]
        valors = ",\n  ".join("(" + ", ".join(valor_sql(v) for v in f) + ")" for f in files)
        linies.append(f"INSERT INTO {taula} ({columnes}) VALUES\n  {valors};\n")
    linies += ["DELIMITER $$", SP_CLASSIFICACIO.strip() + "$$", "DELIMITER ;", ""]
    fitxer.write_text("\n".join(linies), encoding="utf-8")
    print(f"Escrit {fitxer}")


if __name__ == "__main__":
    if "--sql" in sys.argv:
        escriure_sql(Path(__file__).with_name("nba.sql"))
    else:
        crear()
