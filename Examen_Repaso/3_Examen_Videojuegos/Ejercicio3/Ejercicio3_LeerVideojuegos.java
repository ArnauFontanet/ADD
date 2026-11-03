import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class Ejercicio3_LeerVideojuegos {

    public static void main(String[] args) {
        File fichero = new File("mods_organizados/videojuegos.dat");

        if (!fichero.exists()) {
            System.out.println("El fichero " + fichero.getPath() + " no existe. Ejecuta primero Ejercicio3_GuardarVideojuegos.");
            return;
        }

        ArrayList<Videojuego> lista = new ArrayList<>();

        // 1. Leer todos los objetos del fichero binario controlando EOFException
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            while (true) {
                Videojuego v = (Videojuego) ois.readObject();
                lista.add(v);
            }
        } catch (EOFException e) {
            System.out.println("--- Fin de lectura del fichero (EOFException) ---");
        } catch (FileNotFoundException e) {
            System.out.println("Fichero no encontrado: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Clase no encontrada: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error de entrada/salida: " + e.getMessage());
        }

        // 2. Mostrar todos los videojuegos recuperados
        System.out.println("\n=== TODOS LOS VIDEOJUEGOS REGISTRADOS ===");
        for (Videojuego v : lista) {
            System.out.println(v);
        }

        if (lista.isEmpty()) {
            System.out.println("No se han encontrado videojuegos en el fichero.");
            return;
        }

        // 3. Pedir plataforma al usuario y mostrar solo los de esa plataforma
        Scanner sc = new Scanner(System.in);
        System.out.print("\nIntroduce la plataforma a buscar (ej. PC, Switch, PS5): ");
        String plataformaBuscada = sc.nextLine().trim();

        System.out.println("\n=== VIDEOJUEGOS DE LA PLATAFORMA: " + plataformaBuscada + " ===");
        boolean encontrado = false;
        for (Videojuego v : lista) {
            if (v.GetPlataforma().equalsIgnoreCase(plataformaBuscada)) {
                System.out.println(v);
                encontrado = true;
            }
        }
        if (!encontrado) {
            System.out.println("No se encontraron videojuegos para la plataforma '" + plataformaBuscada + "'.");
        }

        // 4. Mostrar el videojuego más antiguo
        System.out.println("\n=== VIDEOJUEGO MÁS ANTIGUO ===");
        Videojuego masAntiguo = lista.get(0);
        for (Videojuego v : lista) {
            if (v.GetAnyo() < masAntiguo.GetAnyo()) {
                masAntiguo = v;
            }
        }
        System.out.println("El videojuego más antiguo es '" + masAntiguo.GetTitulo() + "' del año " + masAntiguo.GetAnyo() + " (" + masAntiguo.GetPlataforma() + ")");

        sc.close();
    }
}
