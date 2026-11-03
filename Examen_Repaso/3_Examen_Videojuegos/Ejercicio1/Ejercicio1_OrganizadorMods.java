import java.io.File;
import java.io.IOException;

public class Ejercicio1_OrganizadorMods {

    public static void main(String[] args) {
        File dirGame = new File("GAME");
        File dirDescargas = new File(dirGame, "descargas");
        File dirOrganizados = new File(dirGame, "mods_organizados");

        // 1. Crear directorios principales si no existen
        if (!dirDescargas.exists()) {
            dirDescargas.mkdirs();
            System.out.println("Directorio creado: " + dirDescargas.getPath());
        }

        if (!dirOrganizados.exists()) {
            dirOrganizados.mkdirs();
            System.out.println("Directorio creado: " + dirOrganizados.getPath());
        }

        // 2. Crear ficheros de prueba vacíos en GAME/descargas
        String[] ficherosPrueba = {
            "textura_espada.png",
            "modelo_casa.obj",
            "sonido_explosion.wav",
            "config_graficos.cfg",
            "readme.txt",
            "patchnotes"
        };

        System.out.println("\n--- Creando ficheros en " + dirDescargas.getPath() + " ---");
        for (String nombreFichero : ficherosPrueba) {
            File f = new File(dirDescargas, nombreFichero);
            try {
                if (f.createNewFile()) {
                    System.out.println("Fichero creado: " + nombreFichero);
                } else {
                    System.out.println("Fichero ya existe: " + nombreFichero);
                }
            } catch (IOException e) {
                System.out.println("Error al crear el fichero " + nombreFichero + ": " + e.getMessage());
            }
        }

        // 3. Recorrer descargas y mover cada fichero según su extensión
        System.out.println("\n--- Moviendo y organizando ficheros ---");
        File[] listaFicheros = dirDescargas.listFiles();
        if (listaFicheros != null) {
            for (File archivo : listaFicheros) {
                if (archivo.isFile()) {
                    String nombre = archivo.getName();
                    String extension;
                    int puntoIndex = nombre.lastIndexOf('.');

                    // Determinar extensión o clasificar como sin_extension
                    if (puntoIndex > 0 && puntoIndex < nombre.length() - 1) {
                        extension = nombre.substring(puntoIndex + 1).toLowerCase();
                    } else {
                        extension = "sin_extension";
                    }

                    File carpetaDestino = new File(dirOrganizados, extension);
                    if (!carpetaDestino.exists()) {
                        carpetaDestino.mkdirs();
                    }

                    File archivoDestino = new File(carpetaDestino, nombre);
                    boolean movido = archivo.renameTo(archivoDestino);
                    if (movido) {
                        System.out.println("Movido: " + nombre + " -> " + carpetaDestino.getPath());
                    } else {
                        System.out.println("Error al mover: " + nombre);
                    }
                }
            }
        }

        // 4. Mostrar cada carpeta organizada con su número de ficheros
        System.out.println("\n--- Resumen de mods organizados ---");
        File[] subcarpetas = dirOrganizados.listFiles();
        if (subcarpetas != null) {
            for (File subcarpeta : subcarpetas) {
                if (subcarpeta.isDirectory()) {
                    File[] ficherosEnSubcarpeta = subcarpeta.listFiles();
                    int numFicheros = (ficherosEnSubcarpeta != null) ? ficherosEnSubcarpeta.length : 0;
                    System.out.println("Carpeta: " + subcarpeta.getName() + " | Ficheros: " + numFicheros);
                }
            }
        }
    }
}
