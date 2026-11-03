import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Ejercicio2_Diario {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            // Asegurar que el directorio de salida existe
            File dirSalida = new File("salida");
            if (!dirSalida.exists()) {
                dirSalida.mkdirs();
            }

            File fichero = new File(dirSalida, "diario.txt");

            // 1. Pedir líneas al usuario y añadirlas al fichero con append=true
            FileWriter fw = new FileWriter(fichero, true);
            BufferedWriter bw = new BufferedWriter(fw);

            System.out.println("Escribe las líneas para el diario (escribe FIN para terminar):");
            while (true) {
                String linea = sc.nextLine();
                if (linea.equalsIgnoreCase("FIN")) {
                    break;
                }
                bw.write(linea);
                bw.newLine();
            }

            bw.close();
            fw.close();

            // 2. Leer el fichero completo con BufferedReader y calcular estadísticas
            FileReader fr = new FileReader(fichero);
            BufferedReader br = new BufferedReader(fr);

            int totalLineas = 0;
            int totalPalabras = 0;
            String lineaMasLarga = "";
            String lineaActual;

            System.out.println("\n--- Contenido del diario ---");
            while ((lineaActual = br.readLine()) != null) {
                totalLineas++;

                // Contar palabras de la línea actual
                String limpia = lineaActual.trim();
                int palabrasLinea = 0;
                if (!limpia.isEmpty()) {
                    String[] tokens = limpia.split("\\s+");
                    palabrasLinea = tokens.length;
                }
                totalPalabras += palabrasLinea;

                // Comprobar si es la línea más larga
                if (lineaActual.length() > lineaMasLarga.length()) {
                    lineaMasLarga = lineaActual;
                }

                String etiquetaPalabras = (palabrasLinea == 1) ? "palabra" : "palabras";
                System.out.println(totalLineas + ": " + lineaActual + " (" + palabrasLinea + " " + etiquetaPalabras + ")");
            }

            br.close();
            fr.close();

            // 3. Mostrar estadísticas finales
            System.out.println("\n--- Estadísticas ---");
            System.out.println("Total líneas: " + totalLineas);
            System.out.println("Total palabras: " + totalPalabras);
            System.out.println("Línea más larga: " + (lineaMasLarga.isEmpty() ? "(ninguna)" : lineaMasLarga));

        } catch (IOException e) {
            System.out.println("Error de entrada/salida: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
