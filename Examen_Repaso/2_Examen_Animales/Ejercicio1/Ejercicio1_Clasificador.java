import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class Ejercicio1_Clasificador {

    public static void main(String[] args) {
        File dirZoo = new File("ZOO");
        File dirRegistro = new File(dirZoo, "registro");
        File dirClasificacion = new File(dirZoo, "clasificacion");

        // 1. Crear el directorio ZOO/registro si no existe
        if (!dirRegistro.exists()) {
            dirRegistro.mkdirs();
            System.out.println("Directorio creado: " + dirRegistro.getPath());
        }

        // Ficheros iniciales a crear
        String[] ficherosIniciales = {
            "leon.mamifero",
            "aguila.ave",
            "tiburon.pez",
            "rana.anfibio",
            "cobra.reptil",
            "ornitorrinco"
        };

        // Crear los ficheros vacíos si no existen
        System.out.println("--- Creando ficheros iniciales en " + dirRegistro.getPath() + " ---");
        for (String nombre : ficherosIniciales) {
            File f = new File(dirRegistro, nombre);
            try {
                if (f.createNewFile()) {
                    System.out.println("Fichero creado: " + nombre);
                } else {
                    System.out.println("Fichero ya existente: " + nombre);
                }
            } catch (IOException e) {
                System.out.println("Error al crear el fichero " + nombre + ": " + e.getMessage());
            }
        }

        // 2. Recorrer ZOO/registro y mover cada fichero según su extensión
        System.out.println("\n--- Moviendo ficheros a ZOO/clasificacion ---");
        File[] ficherosEnRegistro = dirRegistro.listFiles();

        if (ficherosEnRegistro != null && ficherosEnRegistro.length > 0) {
            for (File archivo : ficherosEnRegistro) {
                if (archivo.isFile()) {
                    String nombreArchivo = archivo.getName();
                    int indicePunto = nombreArchivo.lastIndexOf('.');

                    String subcarpeta;
                    if (indicePunto != -1 && indicePunto < nombreArchivo.length() - 1) {
                        subcarpeta = nombreArchivo.substring(indicePunto + 1);
                    } else {
                        subcarpeta = "sin_clasificar";
                    }

                    // Carpeta de destino
                    File carpetaDestino = new File(dirClasificacion, subcarpeta);
                    if (!carpetaDestino.exists()) {
                        carpetaDestino.mkdirs();
                    }

                    // Archivo destino
                    File archivoDestino = new File(carpetaDestino, nombreArchivo);
                    if (archivoDestino.exists()) {
                        archivoDestino.delete();
                    }

                    boolean movido = archivo.renameTo(archivoDestino);
                    if (movido) {
                        System.out.println("Movido: " + nombreArchivo + " -> clasificacion/" + subcarpeta);
                    } else {
                        System.out.println("No se pudo mover: " + nombreArchivo);
                    }
                }
            }
        } else {
            System.out.println("No hay ficheros para clasificar en " + dirRegistro.getPath());
        }

        // 3. Mostrar cada carpeta con el número de ficheros
        System.out.println("\n--- Resumen de clasificación ---");
        if (dirClasificacion.exists() && dirClasificacion.isDirectory()) {
            File[] carpetas = dirClasificacion.listFiles();
            if (carpetas != null) {
                Arrays.sort(carpetas);
                for (File carpeta : carpetas) {
                    if (carpeta.isDirectory()) {
                        File[] archivosEnCarpeta = carpeta.listFiles();
                        int total = (archivosEnCarpeta != null) ? archivosEnCarpeta.length : 0;
                        String palabraFichero = (total == 1) ? "fichero" : "ficheros";
                        System.out.println(carpeta.getName() + " -> " + total + " " + palabraFichero);
                    }
                }
            }
        } else {
            System.out.println("No se encontró el directorio de clasificación.");
        }
    }
}
