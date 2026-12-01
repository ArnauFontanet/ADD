# Hackató NBA · el vostre backend

El professor té la lliga NBA al projector. Vosaltres feu el backend que li dona les dades.
Cada nivell és un quart del partit: com més rutes funcionin, més punts al marcador.

## 1. La base de dades (un cop)

1. Si el vostre usuari de MySQL encara no té permisos sobre `nba`, executeu `00_admin.sql`
   com a root al Workbench.
2. Copieu en aquesta carpeta el fitxer `.env` de `codiADD` (el que té `MYSQL_USER`, `MYSQL_PASSWORD`…).
   Si no en teniu, `db.py` fa servir `alumne` / `123456` a `localhost`.
3. `python crear_bd.py` crea la BD `nba` amb equips, jugadors, partits i el procediment
   `sp_classificacio`. Si la espatlleu, torneu-lo a executar i queda com al principi.

## 2. Posar el backend en marxa

```
pip install -r requirements.txt
python app.py
```

A la consola surt la vostra IP. Si Windows pregunta pel tallafocs, marqueu **Xarxes privades**
i accepteu. `app.py` ja té totes les rutes, però retornen **501 (pendent)**. Només `GET /api/salut`
funciona. El servidor es reinicia sol cada cop que deseu el fitxer.

A `http://127.0.0.1:5000/docs` teniu totes les rutes i les podeu provar des del navegador.

## 3. Registrar-vos

Obriu al navegador l'adreça que hi ha a la pantalla del professor
(`http://IP-DEL-PROFESSOR:5173/#/registre`), poseu el nom del grup i el port (5000) i registreu-vos.
La pàgina us diu si el vostre backend respon.

## 4. Fer la feina

- La pestanya **API** del frontal explica cada ruta: quins camps rep, què ha de retornar,
  els errors i una pista. Cada ruta té un botó **Enviar** per provar-la contra el vostre backend.
- **Comprovar el meu backend** passa les proves automàtiques i us diu què falla i per què.
- El botó **Peticions** mostra cada crida que fa el frontal i què heu respost.
- Quan tingueu el 3r quart, jugueu un partit a **Partits**: en acabar, el resultat s'envia al
  vostre backend.

Ordre: Salt inicial → 1r quart (consultes) → 2n quart (modificar) → 3r quart (transaccions) → 4t quart (procediment).

## Errors típics

- **Un número arriba com `"112"`** o les dates surten rares: passeu cada fila per `fila()`
  (`consulta()` ja ho fa).
- **El professor no hi arriba**: tallafocs, i que la IP sigui la de `ipconfig`.
- **500**: el backend ha petat. L'error complet és a la vostra consola.
- **No s'ha guardat res**: falta `cn.commit()`.
- **Han quedat estadístiques d'un resultat que havia de fallar**: falta `cn.rollback()` abans de
  tornar l'error.
- **Els visitants surten amb el nom del local**: a `GET /api/partits` cal fer dos JOIN a `equip`,
  cadascun amb el seu àlies.
