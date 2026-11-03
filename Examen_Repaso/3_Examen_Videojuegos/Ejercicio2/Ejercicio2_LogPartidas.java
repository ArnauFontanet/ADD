import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Ejercicio2_LogPartidas {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        File dir = new File("mods_organizados");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File archivoLog = new File(dir, "log_partidas.txt");

        // 1. Pedir al usuario líneas de log hasta escribir FIN y añadirlas al fichero en modo append
        System.out.println("=== REGISTRO DE LOG DE PARTIDAS ===");
        System.out.println("Introduce líneas de log para la partida (escribe 'FIN' para terminar):");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoLog, true))) {
            while (true) {
                String linea = sc.nextLine();
                if (linea.equalsIgnoreCase("FIN")) {
                    break;
                }
                bw.write(linea);
                bw.newLine();
            }
            System.out.println("Líneas añadidas correctamente a " + archivoLog.getPath());
        } catch (IOException e) {
            System.out.println("Error al escribir en el fichero: " + e.getMessage());
        }

        // 2. Leer el fichero con BufferedReader y analizar cada línea
        System.out.println("\n=== LECTURA Y ANÁLISIS DEL FICHERO DE LOG ===");
        if (!archivoLog.exists()) {
            System.out.println("El fichero de log no existe.");
            sc.close();
            return;
        }

        int totalLineas = 0;
        int totalPalabras = 0;
        String lineaMasLarga = "";

        try (BufferedReader br = new BufferedReader(new FileReader(archivoLog))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                totalLineas++;

                // Calcular palabras de la línea actual
                int numPalabras = 0;
                String lineaTrimmed = linea.trim();
                if (!lineaTrimmed.isEmpty()) {
                    String[] palabras = lineaTrimmed.split("\\s+");
                    numPalabras = palabras.length;
                }
                totalPalabras += numPalabras;

                // Comprobar si es la línea más larga
                if (linea.length() > lineaMasLarga.length()) {
                    lineaMasLarga = linea;
                }

                System.out.println("Línea " + totalLineas + " (" + numPalabras + " palabras): " + linea);
            }

            // 3. Mostrar resumen estadístico final
            System.out.println("\n--- ESTADÍSTICAS TOTALES ---");
            System.out.println("Total líneas: " + totalLineas);
            System.out.println("Total palabras: " + totalPalabras);
            System.out.println("Línea más larga: " + lineaMasLarga);

        } catch (IOException e) {
            System.out.println("Error al leer el fichero: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
