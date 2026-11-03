package Ejercicio3;
import java.io.*;
import java.util.ArrayList;

public class Ejercicio3_GuardarPeliculas {

    public static void main(String[] args) {
        ArrayList<Pelicula> listaPelis = new ArrayList<Pelicula>();

        listaPelis.add(new Pelicula("Harry Potter 1", 220, 1995, "Magia"));
        listaPelis.add(new Pelicula("Harry Potter 2", 190, 1998, "Magia"));
        listaPelis.add(new Pelicula("Senyor dels anells", 342, 2005, "Fantastic"));
        listaPelis.add(new Pelicula("Lobo de Wall Street", 134, 2015, "Finances"));
        listaPelis.add(new Pelicula("Torrente", 221, 1994, "Humor"));

        try {
            File dirSalida = new File("./Ejercicio3/salida");
            if (!dirSalida.exists()) {
                dirSalida.mkdirs();
            }

            File fichero = new File(dirSalida, "pelis.dat");

            FileOutputStream fos = new FileOutputStream(fichero);
            ObjectOutputStream oos = new ObjectOutputStream(fos);

            oos.writeObject(listaPelis);

            oos.close();
            fos.close();

            System.out.println("Se ha guardado la lista de " + listaPelis.size() + " pelis en: " + fichero.getPath());

        } catch (IOException e) {
            System.out.println("Error de entrada/salida al guardar: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }
    }
}
