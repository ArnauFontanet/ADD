import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Ejercicio2_Observaciones {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        File dirClasificacion = new File("clasificacion");
        if (!dirClasificacion.exists()) {
            dirClasificacion.mkdirs();
        }
        File fichero = new File(dirClasificacion, "observaciones.txt");

        // 1. Pedir observaciones al usuario y añadirlas al fichero (modo append)
        System.out.println("=== REGISTRO DE OBSERVACIONES DEL ZOO ===");
        System.out.println("Introduce observaciones sobre los animales. Escribe 'FIN' para terminar:");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero, true))) {
            while (true) {
                System.out.print("> ");
                String entrada = sc.nextLine();
                if (entrada.equalsIgnoreCase("FIN")) {
                    break;
                }
                bw.write(entrada);
                bw.newLine();
            }
            System.out.println("\nObservaciones guardadas correctamente en " + fichero.getPath());
        } catch (IOException e) {
            System.out.println("Error al escribir en el fichero: " + e.getMessage());
        }

        // 2. Leer el fichero con BufferedReader y analizar cada línea
        System.out.println("\n=== LECTURA DE OBSERVACIONES REGISTRADAS ===");
        int totalLineas = 0;
        int totalPalabras = 0;
        String observacionMasLarga = "";

        if (!fichero.exists()) {
            System.out.println("El fichero " + fichero.getPath() + " no existe.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                totalLineas++;

                // Contar palabras de la línea
                String lineaTrim = linea.trim();
                int palabrasEnLinea = 0;
                if (!lineaTrim.isEmpty()) {
                    String[] tokens = lineaTrim.split("\\s+");
                    palabrasEnLinea = tokens.length;
                }

                totalPalabras += palabrasEnLinea;

                // Comprobar si es la observación más larga
                if (linea.length() > observacionMasLarga.length()) {
                    observacionMasLarga = linea;
                }

                // Mostrar línea numerada con número de palabras
                System.out.println("Línea " + totalLineas + " (" + palabrasEnLinea + " palabras): " + linea);
            }

            // 3. Mostrar resumen final
            System.out.println("\n--- Resumen ---");
            System.out.println("Total de líneas: " + totalLineas);
            System.out.println("Total de palabras: " + totalPalabras);
            System.out.println("Observación más larga: " + observacionMasLarga);

        } catch (IOException e) {
            System.out.println("Error al leer el fichero: " + e.getMessage());
        }
    }
}
