"""Hackato NBA - el vostre backend (FastAPI + MySQL).

    pip install -r requirements.txt
    python app.py              (escolta a 0.0.0.0:5000)
    python app.py 5001         (un altre port)

    Documentacio interactiva: http://127.0.0.1:5000/docs

Totes les rutes ja hi son, pero contesten 501 ("pendent"). La vostra feina es
substituir cada `return per_fer()` pel codi que toca. Cada ruta explica que ha de
retornar; la pestanya API del frontal ho explica amb mes detall i us deixa provar-ho.
El servidor es reinicia sol cada cop que deseu aquest fitxer.

Feu-ho per nivells, com els quarts d'un partit:
    Salt inicial (5)  ->  1r quart (30)  ->  2n quart (30)  ->  3r quart (25)  ->  4t quart (10)

Recordeu, a cada ruta que escrigui a MySQL:
    with closing(connectar()) as cn, closing(cn.cursor()) as cur:
        cur.execute("UPDATE ... WHERE id = %s", (ident,))     # sempre %s, mai f"..."
        cn.commit()                                          # sense commit no es guarda res
"""
import socket
import sys
import warnings                     # us servira al 4t quart (stored_results)
from contextlib import closing
from datetime import date, datetime
from decimal import Decimal
from pathlib import Path

import mysql.connector
import uvicorn
from fastapi import Depends, FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

from db import CONFIG, connectar

NOM_EQUIP = "Canvieu-me"          # TODO: el nom del vostre grup
PORT = 5000

app = FastAPI(title=f"Hackató NBA · {NOM_EQUIP}")

# Les rutes son `def` (no `async def`): mysql-connector es bloquejant i
# FastAPI executa les funcions `def` en un fil a part, sense frenar el servidor.


# ------------------------------------------------------------------ eines (ja fetes)

def net(valor):
    """MySQL torna dates i Decimal, que el JSON no entén. Aixo ho arregla."""
    if isinstance(valor, (date, datetime)):
        return valor.isoformat()[:10]          # "2026-11-27"
    if isinstance(valor, Decimal):             # SUM() torna Decimal
        return int(valor) if valor == valor.to_integral_value() else float(valor)
    return valor


def fila(d: dict) -> dict:
    """Aplica net() a tots els camps d'una fila (cursor amb dictionary=True)."""
    return {k: net(v) for k, v in d.items()}


def error(status: int, missatge: str) -> JSONResponse:
    """Resposta d'error. Exemple: return error(404, "No existeix l'equip 7")"""
    return JSONResponse({"error": missatge}, status_code=status)


def creat(dades: dict) -> JSONResponse:
    """Resposta 201 Created. Exemple: return creat({"id": 41, "nom": "..."})"""
    return JSONResponse(dades, status_code=201)


def per_fer() -> JSONResponse:
    """El que contesten les rutes que encara no heu fet."""
    return error(501, "Ruta encara no implementada")


def consulta(sql: str, params=(), una=False):
    """Un SELECT. Obre i tanca la connexio i ja aplica fila() a cada resultat.

    consulta("SELECT * FROM equip")                          -> llista de diccionaris
    consulta("SELECT * FROM equip WHERE id = %s", (3,), una=True)  -> un diccionari o None
    """
    with closing(connectar()) as cn, closing(cn.cursor(dictionary=True)) as cur:
        cur.execute(sql, params)
        if una:
            r = cur.fetchone()
            return fila(r) if r else None
        return [fila(r) for r in cur.fetchall()]


def enter(valor):
    """Accepta 5 o "5" i torna 5. Si no es un enter, torna None."""
    if isinstance(valor, bool):
        return None
    if isinstance(valor, int):
        return valor
    if isinstance(valor, str) and valor.strip().lstrip("-").isdigit():
        return int(valor)
    return None


def text(valor):
    """El text sense espais als extrems, o None si es buit o no es text."""
    return valor.strip() if isinstance(valor, str) and valor.strip() else None


def data_valida(valor):
    """"2026-12-01" -> "2026-12-01". Qualsevol cosa que no sigui una data -> None."""
    try:
        return date.fromisoformat(valor).isoformat() if isinstance(valor, str) else None
    except ValueError:
        return None


async def cos(request: Request) -> dict:
    """El JSON que ha enviat el frontal, o {} si no n'hi ha.

    S'usa aixi:   def crear_jugador(d: dict = Depends(cos)):
                      nom = text(d.get("nom"))
    """
    try:
        d = await request.json()
    except Exception:
        return {}
    return d if isinstance(d, dict) else {}


@app.exception_handler(mysql.connector.Error)
async def error_mysql(request: Request, e: mysql.connector.Error):
    """Qualsevol error de MySQL que no captureu arriba al frontal com a JSON."""
    if e.errno in (2003, 2005, 1045, 1049):
        return error(503, f"El backend no pot connectar amb MySQL ({e.errno}): {e.msg}")
    return error(500, f"Error de MySQL {e.errno}: {e.msg}")


@app.exception_handler(StarletteHTTPException)
async def error_http(request: Request, e: StarletteHTTPException):
    """404, 405... amb el mateix format {"error": ...} que la resta."""
    return error(e.status_code, str(e.detail))


@app.exception_handler(RequestValidationError)
async def error_validacio(request: Request, e: RequestValidationError):
    """/api/equips/abc (un id que no es un numero) -> 404."""
    return error(404, "Ruta no trobada")


# ------------------------------------------------------------------ SALT INICIAL (ja fet)

@app.get("/api/salut")
def salut():
    """200 {"ok": true, "equip": "..."}"""
    return {"ok": True, "equip": NOM_EQUIP}


# ------------------------------------------------------------------ 1r QUART · consultes (30 punts)

@app.get("/api/equips")
def equips(conferencia: str = ""):
    """200 amb la llista d'equips ordenada per nom. Cada equip:
        {"id", "nom", "ciutat", "abreviatura", "conferencia", "num_jugadors"}
    Si arriba ?conferencia=Est (o Oest), nomes els d'aquella conferencia.

    Pista: LEFT JOIN jugador + GROUP BY. Compteu COUNT(j.id), no COUNT(*):
    els SuperSonics no tenen cap jugador i han de sortir amb num_jugadors = 0.
    """
    # LEFT JOIN perque surtin tambe els equips amb 0 jugadors; COUNT(j.id) evita comptar 1 quan no n'hi ha
    sql = """
        SELECT e.id, e.nom, e.ciutat, e.abreviatura, e.conferencia,
               COUNT(j.id) AS num_jugadors
          FROM equip e
          LEFT JOIN jugador j ON j.equip_id = e.id
    """
    params = ()
    if conferencia:  # filtre opcional ?conferencia=Est o Oest
        sql += " WHERE e.conferencia = %s"
        params = (conferencia,)
    sql += " GROUP BY e.id, e.nom, e.ciutat, e.abreviatura, e.conferencia ORDER BY e.nom"
    return consulta(sql, params)


@app.get("/api/equips/{equip_id}")
def equip(equip_id: int):
    """200 amb un sol equip (mateixos camps que la llista). 404 si no existeix.

    Pista: la mateixa consulta amb WHERE e.id = %s i consulta(..., una=True).
    """
    # una=True retorna un sol diccionari o None si no existeix
    r = consulta("""
        SELECT e.id, e.nom, e.ciutat, e.abreviatura, e.conferencia,
               COUNT(j.id) AS num_jugadors
          FROM equip e
          LEFT JOIN jugador j ON j.equip_id = e.id
         WHERE e.id = %s
         GROUP BY e.id, e.nom, e.ciutat, e.abreviatura, e.conferencia
    """, (equip_id,), una=True)
    if not r:
        return error(404, f"No existeix l'equip {equip_id}")
    return r


@app.get("/api/jugadors")
def jugadors(equip_id: str = ""):
    """200 amb la llista de jugadors, ordenada per equip i dorsal. Cada jugador:
        {"id", "nom", "dorsal", "posicio", "equip_id", "equip"}
    ("equip" es el NOM de l'equip: cal un JOIN.)
    Si arriba ?equip_id=5, nomes els d'aquell equip.

    Pista: e.nom AS equip. Munteu l'SQL en una variable i afegiu el WHERE
    nomes si el parametre arriba.
    """
    # JOIN amb equip per treure el nom de l'equip
    sql = """
    SELECT j.id, j.nom, j.dorsal, j.posicio, j.equip_id, e.nom AS equip
      FROM jugador j
      JOIN equip e ON e.id = j.equip_id
"""
    params = ()
    if equip_id:  # filtre opcional ?equip_id=...
        eid = enter(equip_id)
        if eid is None:
           return error(400, "equip_id invalid")
        sql += " WHERE j.equip_id = %s"
        params = (eid,)
    sql += " ORDER BY e.nom, j.dorsal"
    return consulta(sql, params)
    
@app.get("/api/partits")
def partits(pendents: str = ""):
    """200 amb tots els partits per data (i per id si coincideixen). Cada partit:
        {"id", "data", "local_id", "local", "visitant_id", "visitant",
         "punts_local", "punts_visitant"}
    ("local" i "visitant" son els NOMS dels equips; els punts son null si no s'ha jugat.)
    Si arriba ?pendents=1, nomes els que encara no s'han jugat (punts_local IS NULL).

    Pista: la taula equip surt DUES vegades, amb dos alies diferents:
        JOIN equip el ON el.id = p.local_id
        JOIN equip ev ON ev.id = p.visitant_id
    """
    # Dos JOIN a la mateixa taula equip (alies 'el' per local, 'ev' per visitant)
    sql = """
    SELECT p.id, p.data, p.local_id, el.nom AS local,
           p.visitant_id, ev.nom AS visitant,
           p.punts_local, p.punts_visitant
      FROM partit p
      JOIN equip el ON el.id = p.local_id
      JOIN equip ev ON ev.id = p.visitant_id
"""
    if pendents == "1":  # nomes partits sense resultat
       sql += " WHERE p.punts_local IS NULL"
    sql += " ORDER BY p.data"
    return consulta(sql)

@app.get("/api/partits/{partit_id}/estadistiques")
def estadistiques(partit_id: int):
    """200 amb que ha fet cada jugador en aquest partit, de mes punts a menys:
        [{"jugador_id", "jugador", "equip_id", "punts", "rebots", "assistencies"}, ...]
    Si el partit no s'ha jugat, una llista buida. 404 si el partit no existeix.

    Pista: primer comproveu que el partit existeix; despres estadistica JOIN jugador.
    """
    # Comprovem abans si el partit existeix (si no, seria 404 i no llista buida [])
    if not consulta("SELECT id FROM partit WHERE id = %s", (partit_id,), una=True):
        return error(404, f"No existeix el partit {partit_id}")
    return consulta("""
        SELECT es.jugador_id, j.nom AS jugador, j.equip_id,
            es.punts, es.rebots, es.assistencies
        FROM estadistica es
        JOIN jugador j ON j.id = es.jugador_id
        WHERE es.partit_id = %s
        ORDER BY es.punts DESC, j.nom
    """, (partit_id,))


# ------------------------------------------------------------------ 2n QUART · modificar dades (30 punts)

def esborrar(taula: str, ident: int):
    # Funcio compartida per esborrar un jugador o un partit per id
    with closing(connectar()) as cn, closing(cn.cursor()) as cur:
        try:
            cur.execute(f"DELETE FROM {taula} WHERE id = %s", (ident,))
            if cur.rowcount == 0:  # cap fila afectada = l'id no existeix
                return error(404, f"No existeix {taula} amb id {ident}")
            cn.commit()
            return {"ok": True}
        except mysql.connector.IntegrityError as e:
            cn.rollback()
            # 1451 / 1217 = clau forana: te estadistiques vinculades
            if e.errno in (1451, 1217):
                return error(409, f"No es pot esborrar {taula} {ident} perque te estadistiques")
            raise


@app.post("/api/jugadors")
def crear_jugador(d: dict = Depends(cos)):
    """Fitxar un jugador. Cos: {"nom", "dorsal", "posicio", "equip_id"}, tots obligatoris.
    201 {"id", "nom", "dorsal", "posicio", "equip_id"}
    400 si falta algun camp o el dorsal no es de 0 a 99
    400 si l'equip no existeix (IntegrityError, errno 1452)
    409 si el dorsal ja el porta un altre jugador del mateix equip (errno 1062)

    Pista: INSERT + cn.commit() + cur.lastrowid. No cal cap SELECT abans: la BD ja te
    UNIQUE (equip_id, dorsal) i la clau forana. Captureu mysql.connector.IntegrityError,
    feu cn.rollback() i mireu e.errno.
    """
    # Validem i netegem els camps obligatoris
    nom = text(d.get("nom"))
    dorsal = enter(d.get("dorsal"))
    posicio = text(d.get("posicio"))
    equip_id = enter(d.get("equip_id"))
    if not nom or dorsal is None or not (0 <= dorsal <= 99) or not posicio or equip_id is None:
        return error(400, "Falten camps obligatoris o el dorsal no es valid (0-99)")

    with closing(connectar()) as cn, closing(cn.cursor()) as cur:
        try:
            cur.execute(
                "INSERT INTO jugador (nom, dorsal, posicio, equip_id) VALUES (%s, %s, %s, %s)",
                (nom, dorsal, posicio, equip_id),
            )
            cn.commit()
            return creat({"id": cur.lastrowid, "nom": nom, "dorsal": dorsal, "posicio": posicio, "equip_id": equip_id})
        except mysql.connector.IntegrityError as e:
            cn.rollback()
            if e.errno in (1452, 1216):  # equip_id no existeix (clau forana)
                return error(400, f"No existeix l'equip {equip_id}")
            if e.errno == 1062:  # dorsal duplicat al mateix equip (UNIQUE)
                return error(409, f"El dorsal {dorsal} ja esta agafat en aquest equip")
            raise


@app.put("/api/jugadors/{jugador_id}")
def modificar_jugador(jugador_id: int, d: dict = Depends(cos)):
    """Editar o traspassar un jugador. Mateix cos i mateixes validacions que el POST.
    200 {"id", "nom", "dorsal", "posicio", "equip_id"}
    404 si el jugador no existeix   ·   409 si el dorsal ja esta agafat al nou equip

    Pista: si envieu les mateixes dades que ja hi havia, rowcount es 0 encara que el
    jugador existeixi. Comproveu abans amb un SELECT que existeix.
    """
    nom = text(d.get("nom"))
    dorsal = enter(d.get("dorsal"))
    posicio = text(d.get("posicio"))
    equip_id = enter(d.get("equip_id"))
    if not nom or dorsal is None or not (0 <= dorsal <= 99) or not posicio or equip_id is None:
        return error(400, "Falten camps obligatoris o el dorsal no es valid (0-99)")

    with closing(connectar()) as cn, closing(cn.cursor()) as cur:
        # Comprovem abans si existeix (si enviem iguals dades rowcount seria 0)
        cur.execute("SELECT id FROM jugador WHERE id = %s", (jugador_id,))
        if not cur.fetchone():
            return error(404, f"No existeix el jugador {jugador_id}")
        try:
            cur.execute(
                "UPDATE jugador SET nom = %s, dorsal = %s, posicio = %s, equip_id = %s WHERE id = %s",
                (nom, dorsal, posicio, equip_id, jugador_id),
            )
            cn.commit()
            return {"id": jugador_id, "nom": nom, "dorsal": dorsal, "posicio": posicio, "equip_id": equip_id}
        except mysql.connector.IntegrityError as e:
            cn.rollback()
            if e.errno in (1452, 1216):
                return error(400, f"No existeix l'equip {equip_id}")
            if e.errno == 1062:
                return error(409, f"El dorsal {dorsal} ja esta agafat en aquest equip")
            raise


@app.delete("/api/jugadors/{jugador_id}")
def esborrar_jugador(jugador_id: int):
    """Donar de baixa un jugador. 200 {"ok": true}
    404 si no existeix (rowcount == 0)
    409 si ja ha jugat algun partit: te estadistiques (IntegrityError, errno 1451)
    """
    return esborrar("jugador", jugador_id)


@app.post("/api/partits")
def crear_partit(d: dict = Depends(cos)):
    """Programar un partit. Cos: {"local_id", "visitant_id", "data"} ("AAAA-MM-DD").
    201 {"id", "data", "local_id", "visitant_id"}
    400 si falta algun camp, la data no es valida, local_id == visitant_id,
        o un dels equips no existeix (errno 1452)

    Pista: data_valida() us diu si la data es bona.
    """
    local_id = enter(d.get("local_id"))
    visitant_id = enter(d.get("visitant_id"))
    data = data_valida(d.get("data"))
    # Un equip no pot jugar contra si mateix i la data ha de ser valida
    if local_id is None or visitant_id is None or not data or local_id == visitant_id:
        return error(400, "Dades invalides o equips iguals")

    with closing(connectar()) as cn, closing(cn.cursor()) as cur:
        try:
            cur.execute(
                "INSERT INTO partit (data, local_id, visitant_id) VALUES (%s, %s, %s)",
                (data, local_id, visitant_id),
            )
            cn.commit()
            return creat({"id": cur.lastrowid, "data": data, "local_id": local_id, "visitant_id": visitant_id})
        except mysql.connector.IntegrityError as e:
            cn.rollback()
            if e.errno in (1452, 1216):  # algun dels equips no existeix
                return error(400, "Un dels equips no existeix")
            raise


@app.delete("/api/partits/{partit_id}")
def esborrar_partit(partit_id: int):
    """Treure un partit del calendari. 200 {"ok": true}
    404 si no existeix   ·   409 si ja s'ha jugat: te estadistiques (errno 1451)

    Pista: es igual que esborrar un jugador. Una funcio esborrar(taula, id) us
    estalviaria repetir codi.
    """
    return esborrar("partit", partit_id)


# ------------------------------------------------------------------ 3r QUART · transaccions (25 punts)

@app.post("/api/partits/{partit_id}/resultat")
def registrar_resultat(partit_id: int, d: dict = Depends(cos)):
    """Registrar el resultat d'un partit. Cos:
        {"estadistiques": [{"jugador_id", "punts", "rebots", "assistencies"}, ...]}
    UNA SOLA TRANSACCIO:
        1. Llegir el partit: local_id, visitant_id, punts_local.
             - no existeix          -> 404
             - punts_local no es NULL -> 409 (ja te resultat)
        2. Per cada estadistica:
             - SELECT equip_id del jugador. Si no es ni el local ni el visitant:
               cn.rollback() i 400 (no ha de quedar CAP fila guardada)
             - INSERT a estadistica i sumar els punts al seu equip
        3. UPDATE partit SET punts_local = ..., punts_visitant = ...
        4. cn.commit()
    200 {"id", "punts_local", "punts_visitant"}
    400 tambe si la llista no hi es o es buida.

    Pista: el comprovador envia un jugador d'un tercer equip AL FINAL de la llista
    i despres mira que no hagi quedat cap estadistica guardada.
    """
    ests = d.get("estadistiques")
    if not isinstance(ests, list) or len(ests) == 0:
        return error(400, "Cal enviar una llista d'estadistiques no buida")

    with closing(connectar()) as cn, closing(cn.cursor(dictionary=True)) as cur:
        try:
            # 1. Comprovem que el partit existeix i encara no s'ha jugat
            cur.execute("SELECT local_id, visitant_id, punts_local FROM partit WHERE id = %s", (partit_id,))
            p = cur.fetchone()
            if not p:
                return error(404, f"No existeix el partit {partit_id}")
            if p["punts_local"] is not None:
                return error(409, "El partit ja te resultat")

            punts_local = 0
            punts_visitant = 0

            # 2. Inserim cada estadistica i anem sumant els punts a cada equip
            for item in ests:
                if not isinstance(item, dict):
                    cn.rollback()
                    return error(400, "Format d'estadistica invalid")
                jid = enter(item.get("jugador_id"))
                punts = enter(item.get("punts"))
                rebots = enter(item.get("rebots"))
                assistencies = enter(item.get("assistencies"))
                if jid is None or punts is None or rebots is None or assistencies is None:
                    cn.rollback()
                    return error(400, "Falten camps a les estadistiques")

                # Si el jugador es d'un tercer equip, desfem tota la transaccio (rollback)
                cur.execute("SELECT equip_id FROM jugador WHERE id = %s", (jid,))
                j = cur.fetchone()
                if not j or j["equip_id"] not in (p["local_id"], p["visitant_id"]):
                    cn.rollback()
                    return error(400, f"El jugador {jid} no pertany a cap dels dos equips")

                cur.execute(
                    "INSERT INTO estadistica (partit_id, jugador_id, punts, rebots, assistencies) "
                    "VALUES (%s, %s, %s, %s, %s)",
                    (partit_id, jid, punts, rebots, assistencies),
                )
                if j["equip_id"] == p["local_id"]:
                    punts_local += punts
                else:
                    punts_visitant += punts

            # 3. Guardem el marcador final i confirmem tota la transaccio de cop
            cur.execute(
                "UPDATE partit SET punts_local = %s, punts_visitant = %s WHERE id = %s",
                (punts_local, punts_visitant, partit_id),
            )
            cn.commit()
            return {"id": partit_id, "punts_local": punts_local, "punts_visitant": punts_visitant}
        except mysql.connector.Error:
            cn.rollback()
            raise


@app.delete("/api/partits/{partit_id}/resultat")
def anullar_resultat(partit_id: int):
    """Anul·lar el resultat. UNA SOLA TRANSACCIO:
        DELETE FROM estadistica WHERE partit_id = %s
        UPDATE partit SET punts_local = NULL, punts_visitant = NULL WHERE id = %s
    200 {"ok": true}
    404 si el partit no existeix   ·   409 si encara no s'havia jugat
    """
    with closing(connectar()) as cn, closing(cn.cursor(dictionary=True)) as cur:
        try:
            cur.execute("SELECT punts_local FROM partit WHERE id = %s", (partit_id,))
            p = cur.fetchone()
            if not p:
                return error(404, f"No existeix el partit {partit_id}")
            if p["punts_local"] is None:
                return error(409, "El partit encara no s'havia jugat")

            # Esborrem estadistiques i deixem el marcador a NULL dins la mateixa transaccio
            cur.execute("DELETE FROM estadistica WHERE partit_id = %s", (partit_id,))
            cur.execute("UPDATE partit SET punts_local = NULL, punts_visitant = NULL WHERE id = %s", (partit_id,))
            cn.commit()
            return {"ok": True}
        except mysql.connector.Error:
            cn.rollback()
            raise


# ------------------------------------------------------------------ 4t QUART · procediments (10 punts)

@app.get("/api/classificacio")
def classificacio():
    """200 amb la classificacio, tal com la torna el procediment sp_classificacio
    (ja es a la BD, l'ha creat crear_bd.py). Cada fila:
        {"equip_id", "equip", "abreviatura", "conferencia",
         "jugats", "victories", "derrotes", "punts_favor", "punts_contra"}

    Pista:
        cur.callproc("sp_classificacio")
        for res in cur.stored_results():
            columnes = res.column_names
            for f in res.fetchall():
                ... fila(dict(zip(columnes, f))) ...
    punts_favor ve d'un SUM(): es un Decimal. fila() el converteix.
    """
    with closing(connectar()) as cn, closing(cn.cursor()) as cur:
        cur.callproc("sp_classificacio")  # cridem el procediment de MySQL
        files = []
        # stored_results() recull les taules retornades pel procediment
        for res in cur.stored_results():
            columnes = res.column_names
            for f in res.fetchall():
                # Ajuntem nom de columna + valor i passem fila() per convertir Decimal a int
                files.append(fila(dict(zip(columnes, f))))
        return files


# ------------------------------------------------------------------ arrencada (ja feta)

def ip_local() -> str:
    """La IP d'aquest ordinador a la xarxa de classe (no envia res)."""
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        s.connect(("10.255.255.255", 1))
        return s.getsockname()[0]
    except OSError:
        return "127.0.0.1"
    finally:
        s.close()


if __name__ == "__main__":
    port = int(sys.argv[1]) if len(sys.argv) > 1 else PORT
    try:
        with closing(connectar()):
            print(f"MySQL OK: {CONFIG['user']}@{CONFIG['host']}:{CONFIG['port']}/{CONFIG['database']}")
    except mysql.connector.Error as e:
        print(f"ATENCIO: no puc connectar amb MySQL ({e.errno}): {e.msg}")
        print("El backend arrenca igualment; les rutes retornaran 503 fins que MySQL respongui.")
    print(f"Backend '{NOM_EQUIP}' a http://{ip_local()}:{port}  (registreu aquesta IP i port)")
    print(f"Documentacio: http://127.0.0.1:{port}/docs")
    carpeta = str(Path(__file__).resolve().parent)
    # host="0.0.0.0": que l'ordinador del professor hi pugui arribar.
    # reload=True: es reinicia sol cada cop que deseu el fitxer.
    uvicorn.run(f"{Path(__file__).stem}:app", host="0.0.0.0", port=port, reload=True, app_dir=carpeta, reload_dirs=[carpeta])
