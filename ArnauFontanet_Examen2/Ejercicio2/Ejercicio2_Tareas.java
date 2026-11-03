package Ejercicio2;
import java.io.*;
import java.util.Scanner;

public class Ejercicio2_Tareas {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            File dirSalida = new File("./Ejercicio2/salida");
            if (!dirSalida.exists()) {
                dirSalida.mkdirs();
            }

            File fichero = new File(dirSalida, "tareas.txt");

            FileWriter fw = new FileWriter(fichero, true);
            BufferedWriter bw = new BufferedWriter(fw);

            System.out.println("Escribe las líneas para el diario (escribe SALIR para terminar):");
            while (true) {
                String linea = sc.nextLine();
                if (linea.equalsIgnoreCase("SALIR")) {
                    break;
                }
                bw.write(linea);
                bw.newLine();
            }

            bw.close();
            fw.close();

            FileReader fr = new FileReader(fichero);
            BufferedReader br = new BufferedReader(fr);

            int totalLineas = 0;
            int totalPalabras = 0;
            String lineaMasLarga = "";
            String lineaMasCorta = "";
            String lineaActual;

            System.out.println("\n--- Contenido de tareas ---");
            while ((lineaActual = br.readLine()) != null) {
                if(totalLineas == 0){
                    lineaMasCorta = lineaActual;
                }
                totalLineas++;

                int caracters = lineaActual.length();
                int palabrasLinea = 0;
                
                if (lineaActual.length() > lineaMasLarga.length()) {
                    lineaMasLarga = lineaActual;
                }
                if(lineaActual.length() < lineaMasCorta.length()){
                    lineaMasCorta = lineaActual;
                }

                String etiquetaPalabras = (palabrasLinea == 1) ? "palabra" : "palabras";
                System.out.println(totalLineas + ": " + lineaActual + " ( " + lineaActual.length() + " caracteres)");
            }

            br.close();
            fr.close();

            System.out.println("\n--- Estadísticas ---");
            System.out.println("Total líneas: " + totalLineas);
            System.out.println("Línea más larga: " + (lineaMasLarga.isEmpty() ? "(ninguna)" : lineaMasLarga));
            System.out.println("Línea más corta: " + (lineaMasCorta.isEmpty() ? "(ninguna)" : lineaMasCorta));

        } catch (IOException e) {
            System.out.println("Error de entrada/salida: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
