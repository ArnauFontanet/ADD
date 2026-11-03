import java.io.File;
import java.io.IOException;

public class Ejercicio1_Organizador {

    public static void main(String[] args) {
        try {
            // 1. Crear directorio PROYECTO/entrada y ficheros iniciales vacíos
            File dirEntrada = new File("PROYECTO/entrada");
            if (!dirEntrada.exists()) {
                dirEntrada.mkdirs();
            }

            String[] ficherosIniciales = {
                "informe.txt",
                "datos.csv",
                "foto.JPG",
                "notas.txt",
                "error.log",
                "LEEME"
            };

            for (String nombre : ficherosIniciales) {
                File f = new File(dirEntrada, nombre);
                if (!f.exists()) {
                    f.createNewFile();
                }
            }

            System.out.println("Estructura inicial creada correctamente en: " + dirEntrada.getPath());

            // 2. Recorrer 'entrada' y mover cada fichero a PROYECTO/salida según su extensión
            File dirSalida = new File("PROYECTO/salida");
            if (!dirSalida.exists()) {
                dirSalida.mkdirs();
            }

            File[] ficheros = dirEntrada.listFiles();

            if (ficheros != null) {
                for (File f : ficheros) {  
                    if (f.isFile()) {
                        String nombre = f.getName();
                        int puntoIndex = nombre.lastIndexOf('.');
                        String extension;

                        if (puntoIndex == -1 || puntoIndex == nombre.length() - 1) {
                            extension = "sin_extension";
                        } else {
                            extension = nombre.substring(puntoIndex + 1).toLowerCase();
                        }

                        // Crear subcarpeta de salida sólo si es necesario
                        File carpetaDestino = new File(dirSalida, extension);
                        if (!carpetaDestino.exists()) {
                            carpetaDestino.mkdirs();
                        }

                        // Mover fichero con renameTo()
                        File ficheroDestino = new File(carpetaDestino, nombre);
                        boolean movido = f.renameTo(ficheroDestino);
                        if (movido) {
                            System.out.println("Movido: " + nombre + " -> salida/" + extension + "/" + nombre);
                        } else {
                            System.out.println("Error al mover: " + nombre);
                        }
                    }
                }
            }

            // 3. Mostrar cada carpeta de salida con el número de ficheros que contiene
            System.out.println("\n--- Resumen de carpetas de salida ---");
            File[] carpetas = dirSalida.listFiles();
            if (carpetas != null) {
                for (File c : carpetas) {
                    if (c.isDirectory()) {
                        File[] archivosEnCarpeta = c.listFiles();
                        int total = (archivosEnCarpeta != null) ? archivosEnCarpeta.length : 0;
                        String etiqueta = (total == 1) ? "1 fichero" : total + " ficheros";
                        System.out.println(c.getName() + " -> " + etiqueta);
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error de entrada/salida: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }
    }
}
