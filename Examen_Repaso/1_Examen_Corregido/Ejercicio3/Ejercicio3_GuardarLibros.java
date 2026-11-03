import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class Ejercicio3_GuardarLibros {

    public static void main(String[] args) {
        // 1. Crear la lista con 5 libros (al menos 2 de la misma editorial)
        ArrayList<Libro> listaLibros = new ArrayList<Libro>();

        listaLibros.add(new Libro("Don Quijote", 980, "978-84-667-5500-9", "Anaya"));
        listaLibros.add(new Libro("Harry Potter", 350, "978-84-7888-445-2", "Salamandra"));
        listaLibros.add(new Libro("El Hobbit", 310, "978-84-450-7752-8", "Minotauro"));
        listaLibros.add(new Libro("Cien años de soledad", 471, "978-84-397-2836-8", "Salamandra"));
        listaLibros.add(new Libro("1984", 326, "978-84-667-0050-4", "Anaya"));

        try {
            // Crear el directorio salida si no existe
            File dirSalida = new File("salida");
            if (!dirSalida.exists()) {
                dirSalida.mkdirs();
            }

            File fichero = new File(dirSalida, "libros.dat");

            // 2. Guardar el ArrayList completo directamente mediante ObjectOutputStream
            FileOutputStream fos = new FileOutputStream(fichero);
            ObjectOutputStream oos = new ObjectOutputStream(fos);

            oos.writeObject(listaLibros);

            oos.close();
            fos.close();

            System.out.println("Se ha guardado la lista de " + listaLibros.size() + " libros en: " + fichero.getPath());

        } catch (IOException e) {
            System.out.println("Error de entrada/salida al guardar: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }
    }
}
