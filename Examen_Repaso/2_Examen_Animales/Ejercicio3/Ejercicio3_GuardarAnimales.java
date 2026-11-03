import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class Ejercicio3_GuardarAnimales {

    public static void main(String[] args) {
        // 1. Crear el directorio clasificacion si no existe
        File dirClasificacion = new File("clasificacion");
        if (!dirClasificacion.exists()) {
            dirClasificacion.mkdirs();
        }

        File fichero = new File(dirClasificacion, "animales.dat");

        // 2. Crear ArrayList con 5 animales (al menos 2 del mismo habitat)
        ArrayList<Animal> listaAnimales = new ArrayList<Animal>();
        listaAnimales.add(new Animal("Simba", "León", 8, "Sabana"));
        listaAnimales.add(new Animal("Dumbo", "Elefante", 15, "Sabana"));
        listaAnimales.add(new Animal("Flipper", "Delfín", 6, "Acuático"));
        listaAnimales.add(new Animal("Bambi", "Ciervo", 4, "Bosque"));
        listaAnimales.add(new Animal("Robin", "Zorro", 3, "Bosque"));

        System.out.println("=== GUARDAR ANIMALES ===");
        System.out.println("Lista de animales a guardar:");
        for (Animal a : listaAnimales) {
            System.out.println(" - " + a.GetNombre() + " (" + a.GetEspecie() + "), Edad: " + a.GetEdad() + ", Hábitat: " + a.GetHabitat());
        }

        // 3. Guardar los animales en clasificacion/animales.dat
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            for (Animal animal : listaAnimales) {
                oos.writeObject(animal);
            }
            System.out.println("\nÉxito: Se han guardado " + listaAnimales.size() + " animales en " + fichero.getPath());
        } catch (IOException e) {
            System.out.println("Error al guardar los animales: " + e.getMessage());
        }
    }
}
