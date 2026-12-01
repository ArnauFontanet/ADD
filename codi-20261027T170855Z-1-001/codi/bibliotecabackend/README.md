# PR · Repositori de la biblioteca

Mòdul reutilitzable (`repositori.py`) que encapsula totes les operacions contra MySQL perquè un backend (`main.py` amb FastAPI o proves per consola) les pugui usar sense saber res de SQL ni del connector.

## Fitxers

- `db.py`: connexió a la base de dades (`connectar()`).
- `repositori.py`: funcions d'accés a dades retornant diccionaris.
- `main.py`: API REST amb FastAPI + proves per consola dels casos bons i dolents, deixant la BD neta.

## Mapa funció → criteri

| Funció / Fitxer | Criteri | Què aplica |
|---|---|---|
| `connectar()` (`db.py`) | 2.3, 2.4, 2.9 | Connexió centralitzada a MySQL i tancament segur |
| `llistar_llibres()` | 2.7, 2.8, 2.9 | `SELECT` amb `JOIN`, `dictionary=True`, `with closing` |
| `cercar()` | 2.1, 2.7, 2.8 | Consulta parametritzada (`%s`) amb `LIKE` i `JOIN` |
| `alta_soci()` | 2.1, 2.6 | `INSERT` parametritzat, `lastrowid`, `commit` i control d'error 1062 |
| `prestar()` | 2.6, 2.10 | Transacció (`UPDATE` + `INSERT`), `rowcount`, `commit` / `rollback` |
| `retornar()` | 2.6, 2.10 | Transacció inversa (`UPDATE` préstec + `UPDATE` llibre), `commit` / `rollback` |

## Com executar

Proves per consola:
```bash
python main.py
```

Servidor FastAPI:
```bash
uvicorn main:app --reload
```
Documentació interactiva un cop arrencat: `http://127.0.0.1:8000/docs`
