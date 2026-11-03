package Ejercicio3;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Ejercicio3_LeerPeliculas {

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        File fichero = new File("./Ejercicio3/salida/pelis.dat");

        if (!fichero.exists()) {
            System.out.println("El fichero 'salida/pelis.dat' no existe. Ejecuta primero Ejercicio3_GuardarPeliculas.");
            return;
        }

        Scanner sc = new Scanner(System.in);

        try {
            FileInputStream fis = new FileInputStream(fichero);
            ObjectInputStream ois = new ObjectInputStream(fis);

            ArrayList<Pelicula> listaPeliculas = (ArrayList<Pelicula>) ois.readObject();

            ois.close();
            fis.close();

            System.out.println("=== TODOS LAS PELICULAS ===");
            for (Pelicula p : listaPeliculas) {
                System.out.println(p);
            }

            System.out.print("\nIntroduce el nombre de un genero: ");
            String genereBuscat = sc.nextLine().trim();

            System.out.println("\nPelicules del genere '" + genereBuscat + "':");
            boolean encontrado = false;
            for (Pelicula p : listaPeliculas) {
                if (p.getGenere().equalsIgnoreCase(genereBuscat)) {
                    System.out.println(p);
                    encontrado = true;
                }
            }

            if (!encontrado) {
                System.out.println("No hay pelis de ese genero");
            }

            int totalDuracio = 0;
            int totalPelis = 0;
            for (Pelicula p : listaPeliculas) {
                totalDuracio += p.getDuracio();
                totalPelis ++;
            }

            if (totalDuracio != 0) {
                System.out.println("\nDuracion media de las peliculas: " + (totalDuracio / totalPelis));
            }

        } catch (IOException e) {
            System.out.println("Error de entrada/salida al leer: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Error de clase no encontrada: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
