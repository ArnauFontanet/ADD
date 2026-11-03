# EXAMEN PRÁCTICA - ANIMALES
## Acceso a datos - 2n DAM

---

### Instrucciones Generales
- Este examen de práctica tiene como objetivo afianzar los conceptos fundamentales del módulo de **Acceso a Datos**: manejo de ficheros y directorios (`File`), flujos de caracteres con buffer (`BufferedReader`, `BufferedWriter`, `FileWriter`), serialización binaria de objetos (`ObjectOutputStream`, `ObjectInputStream`), y procesamiento de documentos XML mediante el API DOM (`DocumentBuilderFactory`, `DocumentBuilder`, `Document`).
- **Puntuación total**: 10 puntos.
- **Importante**: No utilices declaraciones de paquetes (`package ...;`) en los archivos Java para facilitar la compilación directa desde la línea de comandos.
- Mantén el código claro, estructurado y gestiona adecuadamente las excepciones de E/S (`IOException`, `Exception`).

---

### Ejercicio 1: Clasificador de Animales (2 puntos)
**Archivo:** `Ejercicio1_Clasificador.java`

Se desea implementar un sistema de clasificación automática de archivos según la especie o categoría del animal indicada en la extensión del fichero.

#### Requerimientos:
1. **Creación del entorno inicial**:
   - Crear el directorio `ZOO/registro` (si no existe).
   - Crear dentro de `ZOO/registro` los siguientes ficheros vacíos de prueba:
     - `leon.mamifero`
     - `aguila.ave`
     - `tiburon.pez`
     - `rana.anfibio`
     - `cobra.reptil`
     - `ornitorrinco` *(sin extensión)*
2. **Clasificación y movimiento de ficheros**:
   - Recorrer todos los ficheros existentes en `ZOO/registro`.
   - Analizar la extensión de cada fichero:
     - Si el fichero tiene extensión (por ejemplo, `.mamifero`), debe moverse a la subcarpeta correspondiente dentro de `ZOO/clasificacion/` (ej: `ZOO/clasificacion/mamifero/leon.mamifero`).
     - Si el fichero no tiene extensión o termina en punto sin extensión, debe moverse a `ZOO/clasificacion/sin_clasificar/`.
   - Si la carpeta de destino no existe, el programa debe crearla automáticamente.
3. **Resumen final**:
   - Una vez movidos todos los archivos, listar todas las subcarpetas creadas en `ZOO/clasificacion/` indicando el número de ficheros que contiene cada una.
   - **Formato de salida esperado:**
     ```text
     --- Resumen de clasificación ---
     anfibio -> 1 fichero
     ave -> 1 fichero
     mamifero -> 1 fichero
     pez -> 1 fichero
     reptil -> 1 fichero
     sin_clasificar -> 1 fichero
     ```

---

### Ejercicio 2: Registro de Observaciones (2 puntos)
**Archivo:** `Ejercicio2_Observaciones.java`

Los cuidadores del zoológico necesitan registrar observaciones diarias sobre el comportamiento de los animales.

#### Requerimientos:
1. **Escritura de observaciones**:
   - Solicitar al usuario mediante consola (`Scanner`) que introduzca frases u observaciones.
   - La introducción de datos continuará hasta que el usuario escriba la palabra clave `FIN` (en mayúsculas o minúsculas).
   - Cada observación introducida debe añadirse al final del archivo `clasificacion/observaciones.txt` (modo *append*, sin sobreescribir las observaciones anteriores), cada una en una línea independiente. Usa `BufferedWriter` y `FileWriter`.
2. **Lectura y análisis**:
   - Abrir y leer el fichero `clasificacion/observaciones.txt` utilizando `BufferedReader`.
   - Mostrar por pantalla cada línea leída numerada secuencialmente (Línea 1, Línea 2, ...), indicando cuántas palabras contiene esa línea y su texto.
3. **Estadísticas finales**:
   - Al finalizar la lectura, calcular y mostrar:
     - Número total de líneas registradas en el archivo.
     - Número total de palabras acumuladas en el archivo.
     - El contenido íntegro de la observación más larga (con mayor número de caracteres).
   - **Ejemplo de salida esperada:**
     ```text
     Línea 1 (5 palabras): El león macho durmió toda la mañana.
     Línea 2 (6 palabras): El águila imperial fue alimentada a las 10h.
     Línea 3 (4 palabras): El tiburón nadó rápido.

     --- Resumen de Observaciones ---
     Total de líneas: 3
     Total de palabras: 15
     Observación más larga: El águila imperial fue alimentada a las 10h.
     ```

---

### Ejercicio 3: Guardar y Leer Animales (3 puntos)
**Archivos:** `Animal.java`, `Ejercicio3_GuardarAnimales.java`, `Ejercicio3_LeerAnimales.java`

Se requiere gestionar ficheros binarios de objetos serializados que representen fichas de animales.

#### Parte A: Clase `Animal.java`
- Debe implementar la interfaz `Serializable`.
- **Atributos privados:**
  - `String nombre`
  - `String especie`
  - `int edad`
  - `String habitat`
- **Métodos requeridos:**
  - Constructor por omisión y constructor completo con todos los parámetros.
  - Getters para cada atributo siguiendo la convención: `GetNombre()`, `GetEspecie()`, `GetEdad()`, `GetHabitat()`.
  - Método `toString()` que devuelva una representación clara y legible de los datos del animal.

#### Parte B: Programa `Ejercicio3_GuardarAnimales.java`
- Crear una lista (`ArrayList<Animal>`) con al menos **5 animales** diferentes.
- Asegurar que al menos **2 animales** compartan el mismo hábitat (por ejemplo: "Sabana", "Bosque", "Acuático").
- Guardar la información en el fichero binario `clasificacion/animales.dat` mediante `ObjectOutputStream`.
- Asegurar que el directorio de salida existe antes de guardar.
- Notificar al usuario cuando el proceso termine correctamente.

#### Parte C: Programa `Ejercicio3_LeerAnimales.java`
- Leer los animales almacenados en `clasificacion/animales.dat` mediante `ObjectInputStream` hasta alcanzar el final del archivo (`EOFException`).
- Mostrar en consola el listado completo de los animales leídos.
- Solicitar al usuario mediante consola (`Scanner`) que introduzca el nombre de un hábitat.
- Filtrar y mostrar únicamente los animales cuyo hábitat coincida con el introducido (ignorar mayúsculas/minúsculas).
- Identificar y mostrar por pantalla cuál es el **animal más viejo** (con mayor edad).

---

### Ejercicio 4: Lectura de XML (3 puntos)
**Archivos:** `reserva.xml`, `Ejercicio4_LeerXML.java`

Se dispone del siguiente archivo XML llamado `reserva.xml` que contiene información sobre una reserva natural:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<reserva>
  <nombre>Reserva Natural Delta del Ebro</nombre>
  <responsable>Carles Mestres</responsable>
  <animales>
    <animal zona="sabana"><nombre>Leon</nombre><peso>190.5</peso></animal>
    <animal zona="bosque"><nombre>Ciervo</nombre><peso>85.3</peso></animal>
    <animal zona="sabana"><nombre>Elefante</nombre><peso>5200.0</peso></animal>
    <animal zona="acuatica"><nombre>Delfin</nombre><peso>150.0</peso></animal>
    <animal zona="bosque"><nombre>Zorro</nombre><peso>6.8</peso></animal>
  </animales>
</reserva>
```

#### Requerimientos de `Ejercicio4_LeerXML.java`:
1. **Carga y parseo con DOM**:
   - Usar `DocumentBuilderFactory` y `DocumentBuilder` para cargar y parsear el archivo `reserva.xml`.
   - Normalizar el documento (`doc.getDocumentElement().normalize()`).
2. **Información general**:
   - Obtener y mostrar por pantalla el nombre de la reserva (`<nombre>`) y el nombre del responsable (`<responsable>`).
3. **Listado detallado**:
   - Recorrer todos los elementos `<animal>`.
   - Extraer y mostrar el nombre del animal, el valor del atributo `zona` y su `peso` en kg.
4. **Cálculos y estadísticas**:
   - Calcular y mostrar el **peso medio** de todos los animales registrados.
   - Determinar y mostrar cuál es el **animal más pesado** (su nombre y peso).
   - Contar y mostrar:
     - Cuántos animales pesan **más de 100 kg**.
     - Cuántos animales pesan **100 kg o menos**.
