import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class Ejercicio3_LeerAnimales {

    public static void main(String[] args) {
        File fichero = new File("clasificacion/animales.dat");
        if (!fichero.exists()) {
            // Intentar buscar en el directorio actual por si se ejecuta desde clasificacion
            File alternativo = new File("animales.dat");
            if (alternativo.exists()) {
                fichero = alternativo;
            } else {
                System.out.println("No se encontró el fichero: " + fichero.getPath());
                System.out.println("Asegúrate de ejecutar primero Ejercicio3_GuardarAnimales.");
                return;
            }
        }

        ArrayList<Animal> animales = new ArrayList<Animal>();

        // 1. Leer los animales del fichero binario
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            while (true) {
                Object obj = ois.readObject();
                if (obj instanceof Animal) {
                    animales.add((Animal) obj);
                } else if (obj instanceof ArrayList<?>) {
                    ArrayList<?> lista = (ArrayList<?>) obj;
                    for (Object item : lista) {
                        if (item instanceof Animal) {
                            animales.add((Animal) item);
                        }
                    }
                }
            }
        } catch (EOFException e) {
            // Se ha alcanzado el final del fichero normalmente
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al leer el fichero: " + e.getMessage());
            return;
        }

        // 2. Mostrar todos los animales
        System.out.println("=== LISTADO COMPLETO DE ANIMALES ===");
        if (animales.isEmpty()) {
            System.out.println("No hay animales registrados en el fichero.");
            return;
        }

        for (Animal a : animales) {
            System.out.println(a.toString());
        }

        // 3. Pedir al usuario un hábitat y filtrar
        Scanner sc = new Scanner(System.in);
        System.out.print("\nIntroduce un hábitat para filtrar (ej: Sabana, Bosque, Acuático): ");
        String habitatBuscado = sc.nextLine().trim();

        System.out.println("\n--- Animales en el hábitat '" + habitatBuscado + "' ---");
        int encontrados = 0;
        for (Animal a : animales) {
            if (a.GetHabitat().equalsIgnoreCase(habitatBuscado)) {
                System.out.println(" - " + a.GetNombre() + " (" + a.GetEspecie() + "), " + a.GetEdad() + " años");
                encontrados++;
            }
        }
        if (encontrados == 0) {
            System.out.println("No se encontraron animales en el hábitat '" + habitatBuscado + "'.");
        }

        // 4. Mostrar el animal más viejo
        Animal masViejo = null;
        for (Animal a : animales) {
            if (masViejo == null || a.GetEdad() > masViejo.GetEdad()) {
                masViejo = a;
            }
        }

        System.out.println("\n--- Animal más viejo ---");
        if (masViejo != null) {
            System.out.println("El animal más viejo es " + masViejo.GetNombre() + " (" + masViejo.GetEspecie() + ") con " + masViejo.GetEdad() + " años (Hábitat: " + masViejo.GetHabitat() + ").");
        }
    }
}
