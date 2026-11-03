import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class Ejercicio3_LeerLibros {

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        File fichero = new File("salida/libros.dat");

        if (!fichero.exists()) {
            System.out.println("El fichero 'salida/libros.dat' no existe. Ejecuta primero Ejercicio3_GuardarLibros.");
            return;
        }

        Scanner sc = new Scanner(System.in);

        try {
            FileInputStream fis = new FileInputStream(fichero);
            ObjectInputStream ois = new ObjectInputStream(fis);

            // Leer directamente el ArrayList completo con readObject y casteo
            ArrayList<Libro> listaLibros = (ArrayList<Libro>) ois.readObject();

            ois.close();
            fis.close();

            // 1. Mostrar todos los libros
            System.out.println("=== TODOS LOS LIBROS ===");
            for (Libro l : listaLibros) {
                System.out.println(l);
            }

            // 2. Pedir al usuario una editorial y mostrar sólo los libros correspondientes
            System.out.print("\nIntroduce el nombre de una editorial: ");
            String editorialBuscada = sc.nextLine().trim();

            System.out.println("\nLibros de la editorial '" + editorialBuscada + "':");
            boolean encontrado = false;
            for (Libro l : listaLibros) {
                if (l.getEditorial().equalsIgnoreCase(editorialBuscada)) {
                    System.out.println(l);
                    encontrado = true;
                }
            }

            if (!encontrado) {
                System.out.println("No hay libros de esa editorial");
            }

            // 3. Mostrar el libro con más páginas
            Libro libroMasPaginas = null;
            for (Libro l : listaLibros) {
                if (libroMasPaginas == null || l.getPaginas() > libroMasPaginas.getPaginas()) {
                    libroMasPaginas = l;
                }
            }

            if (libroMasPaginas != null) {
                System.out.println("\nLibro con más páginas:");
                System.out.println(libroMasPaginas.getTitulo() + " (" + libroMasPaginas.getPaginas() + " páginas)");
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
