from contextlib import closing
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

from db import connectar
from repositori import llistar_llibres, cercar, alta_soci, prestar, retornar

app = FastAPI(title="Biblioteca API")


class SociIn(BaseModel):
    nom: str
    email: str


class PrestecIn(BaseModel):
    soci_id: int
    llibre_id: int


@app.get("/llibres")
def api_llistar_llibres():
    with closing(connectar()) as cn:
        return llistar_llibres(cn)


@app.get("/llibres/cercar")
def api_cercar(text: str):
    with closing(connectar()) as cn:
        return cercar(cn, text)


@app.post("/socis")
def api_alta_soci(soci: SociIn):
    with closing(connectar()) as cn:
        try:
            return alta_soci(cn, soci.nom, soci.email)
        except ValueError as e:
            raise HTTPException(status_code=400, detail=str(e))


@app.post("/prestecs")
def api_prestar(prestec: PrestecIn):
    with closing(connectar()) as cn:
        try:
            return prestar(cn, prestec.soci_id, prestec.llibre_id)
        except ValueError as e:
            raise HTTPException(status_code=400, detail=str(e))


@app.post("/prestecs/{prestec_id}/retornar")
def api_retornar(prestec_id: int):
    with closing(connectar()) as cn:
        try:
            return retornar(cn, prestec_id)
        except ValueError as e:
            raise HTTPException(status_code=400, detail=str(e))


if __name__ == "__main__":
    with closing(connectar()) as cn:

        # 1. Llistar tots els llibres
        print("--- 1) Llistar llibres ---")
        for ll in llistar_llibres(cn):
            print(f"  [{ll['id']}] {ll['titol']} - {ll['autor']} ({ll['disponibles']} disp.)")

        # 2. Cercar per titol
        print("\n--- 2) Cercar 'robot' ---")
        print(" ", cercar(cn, "robot"))

        # 3. Alta de soci (cas bo i cas dolent: email repetit)
        print("\n--- 3) Alta soci ---")
        soci = alta_soci(cn, "Pau Ferrer", "pau.prova@exemple.cat")
        print("  Creat:", soci)
        try:
            alta_soci(cn, "Pau Duplicat", "pau.prova@exemple.cat")
        except ValueError as e:
            print("  Error esperat:", e)

        # 4. Prestar (cas bo, cas dolent sense exemplars, cas dolent soci inexistent)
        print("\n--- 4) Prestar ---")
        prestec = prestar(cn, soci["id"], 3)
        print("  Prestec creat:", prestec)

        try:
            prestar(cn, soci["id"], 5)  # llibre 5 te 0 disponibles
        except ValueError as e:
            print("  Error esperat (sense exemplars):", e)

        try:
            prestar(cn, 999, 3)  # soci 999 no existeix
        except ValueError as e:
            print("  Error esperat (soci inexistent):", e)

        # 5. Retornar (cas bo i cas dolent ja retornat)
        print("\n--- 5) Retornar ---")
        print("  Retornat:", retornar(cn, prestec["id"]))
        try:
            retornar(cn, prestec["id"])
        except ValueError as e:
            print("  Error esperat (ja retornat):", e)

        # 6. Neteja: deixem la BD com estava
        with closing(cn.cursor()) as cur:
            cur.execute("DELETE FROM prestec WHERE id = %s", (prestec["id"],))
            cur.execute("DELETE FROM soci WHERE id = %s", (soci["id"],))
            cn.commit()
        print("\n--- BD deixada com estava ---")
