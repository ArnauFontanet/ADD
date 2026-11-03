# EXAMEN PRÁCTICA - VIDEOJUEGOS
## Acceso a datos - 2n DAM

**Puntuación total:** 10 puntos  
**Tiempo estimado:** 2 horas  
**Normas generales:**
- No utilices declaraciones de paquete (`package`) en los archivos Java.
- Maneja las excepciones con bloques `try-catch` simples.
- Utiliza las clases estándar de entrada/salida de Java (`File`, `BufferedReader`, `BufferedWriter`, `FileWriter`, `ObjectOutputStream`, `ObjectInputStream`, `Scanner`, `ArrayList`).
- Para el parseo de XML, utiliza el parser DOM estándar con `DocumentBuilderFactory`.
- Muestra la información por consola usando `System.out.println`.

---

### Ejercicio 1: Organizador de Mods (2 puntos)
**Archivo:** `Ejercicio1_OrganizadorMods.java`

Un estudio de desarrollo de videojuegos necesita organizar los archivos de mods descargados por la comunidad.

**Requisitos:**
1. Crea mediante código el directorio `GAME/descargas`.
2. Dentro de dicho directorio, crea los siguientes ficheros vacíos:
   - `textura_espada.png`
   - `modelo_casa.obj`
   - `sonido_explosion.wav`
   - `config_graficos.cfg`
   - `readme.txt`
   - `patchnotes` (sin extensión)
3. Recorre el directorio `GAME/descargas` y mueve cada fichero al directorio `GAME/mods_organizados` clasificándolo en una subcarpeta según su extensión:
   - Los ficheros `.png` se moverán a `GAME/mods_organizados/png/`
   - Los ficheros `.obj` se moverán a `GAME/mods_organizados/obj/`
   - Los ficheros `.wav` se moverán a `GAME/mods_organizados/wav/`
   - Los ficheros `.cfg` se moverán a `GAME/mods_organizados/cfg/`
   - Los ficheros `.txt` se moverán a `GAME/mods_organizados/txt/`
   - Los ficheros sin extensión deben moverse a `GAME/mods_organizados/sin_extension/`
   *(Nota: si la subcarpeta de destino no existe, el programa debe crearla automáticamente).*
4. Al finalizar la organización, recorre las subcarpetas dentro de `GAME/mods_organizados` y muestra por pantalla el nombre de cada carpeta y el número de ficheros que contiene.

---

### Ejercicio 2: Log de partidas (2 puntos)
**Archivo:** `Ejercicio2_LogPartidas.java`

Se desea registrar los eventos de las partidas en un fichero de texto plano y posteriormente analizar dicho registro.

**Requisitos:**
1. Solicita al usuario líneas de log por consola utilizando `Scanner` hasta que introduzca la palabra clave `FIN`.
2. Añade (modo append) cada una de las líneas introducidas al fichero `mods_organizados/log_partidas.txt` utilizando `BufferedWriter` y `FileWriter`.
3. A continuación, abre y lee el fichero `mods_organizados/log_partidas.txt` línea por línea utilizando `BufferedReader`.
4. Para cada línea leída, muéstrala por consola numerada y mostrando la cantidad de palabras que contiene.
5. Al final de la lectura, calcula y muestra:
   - El número total de líneas del fichero.
   - El número total de palabras acumuladas.
   - La línea con mayor longitud (más caracteres).

---

### Ejercicio 3: Guardar y leer videojuegos (3 puntos)
**Archivos:** `Videojuego.java`, `Ejercicio3_GuardarVideojuegos.java`, `Ejercicio3_LeerVideojuegos.java`

#### 3.1 Clase `Videojuego.java`
- Debe implementar la interfaz `Serializable`.
- Atributos privados:
  - `String titulo`
  - `String genero`
  - `int anyo`
  - `String plataforma`
- Constructores:
  - Constructor por omisión (valores por defecto).
  - Constructor con todos los parámetros.
- Métodos getter con el prefijo `Get` en mayúscula (ej. `GetTitulo()`, `GetGenero()`, `GetAnyo()`, `GetPlataforma()`).
- Método `toString()` sobrescrito para mostrar la información del videojuego de manera legible.

#### 3.2 Programa `Ejercicio3_GuardarVideojuegos.java`
- Crea una lista (`ArrayList<Videojuego>`) con al menos 5 videojuegos (asegúrate de que al menos 2 compartan la misma plataforma).
- Guarda los objetos de la lista en el fichero binario `mods_organizados/videojuegos.dat` utilizando `ObjectOutputStream`.
- Si el directorio `mods_organizados` no existe, debe crearse previamente.

#### 3.3 Programa `Ejercicio3_LeerVideojuegos.java`
- Lee los objetos del fichero `mods_organizados/videojuegos.dat` utilizando `ObjectInputStream`, controlando el final del fichero mediante la captura de `EOFException`.
- Muestra todos los videojuegos recuperados por consola.
- Solicita al usuario por teclado (mediante `Scanner`) el nombre de una plataforma (por ejemplo, "PC", "PS5", "Switch").
- Filtra y muestra por pantalla únicamente los videojuegos pertenecientes a la plataforma introducida.
- Localiza y muestra cuál es el videojuego más antiguo de la lista y su año de lanzamiento.

---

### Ejercicio 4: Lectura de XML (3 puntos)
**Archivos:** `Ejercicio4_LeerXML.java`, `tienda.xml`

Dado el siguiente fichero XML denominado `tienda.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<tienda>
  <nombre>GameShop Barcelona</nombre>
  <gerente>Pau Garcia</gerente>
  <videojuegos>
    <videojuego plataforma="PC"><titulo>Minecraft</titulo><precio>23.95</precio></videojuego>
    <videojuego plataforma="PS5"><titulo>God of War</titulo><precio>69.99</precio></videojuego>
    <videojuego plataforma="PC"><titulo>Valorant</titulo><precio>0.0</precio></videojuego>
    <videojuego plataforma="Switch"><titulo>Zelda TOTK</titulo><precio>59.99</precio></videojuego>
    <videojuego plataforma="PS5"><titulo>Spider-Man 2</titulo><precio>79.99</precio></videojuego>
  </videojuegos>
</tienda>
```

**Requisitos:**
1. Parsea el fichero `tienda.xml` utilizando el API DOM (`DocumentBuilderFactory`, `DocumentBuilder`, `Document`).
2. Obtén y muestra por consola el nombre de la tienda y el nombre del gerente.
3. Recorre todos los elementos `<videojuego>` y muestra para cada uno su título, plataforma (atributo) y precio.
4. Calcula y muestra al finalizar:
   - El precio medio de los videojuegos de la tienda.
   - El título y precio del videojuego más caro.
   - Cuántos videojuegos tienen un precio superior a 50€.
   - Cuántos videojuegos tienen un precio inferior a 50€.
