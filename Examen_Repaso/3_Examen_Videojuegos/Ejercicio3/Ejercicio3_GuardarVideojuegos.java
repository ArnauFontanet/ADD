import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class Ejercicio3_GuardarVideojuegos {

    public static void main(String[] args) {
        // 1. Crear el ArrayList con 5 videojuegos (al menos 2 de la misma plataforma)
        ArrayList<Videojuego> listaVideojuegos = new ArrayList<>();
        listaVideojuegos.add(new Videojuego("The Legend of Zelda: Breath of the Wild", "Aventura", 2017, "Switch"));
        listaVideojuegos.add(new Videojuego("Super Mario Odyssey", "Plataformas", 2017, "Switch"));
        listaVideojuegos.add(new Videojuego("The Witcher 3: Wild Hunt", "RPG", 2015, "PC"));
        listaVideojuegos.add(new Videojuego("Elden Ring", "Action RPG", 2022, "PC"));
        listaVideojuegos.add(new Videojuego("God of War Ragnarök", "Acción", 2022, "PS5"));

        // 2. Preparar el directorio y fichero de destino
        File dir = new File("mods_organizados");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File fichero = new File(dir, "videojuegos.dat");

        // 3. Guardar los objetos en el fichero binario mediante ObjectOutputStream
        System.out.println("=== GUARDANDO VIDEOJUEGOS EN " + fichero.getPath() + " ===");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            for (Videojuego v : listaVideojuegos) {
                oos.writeObject(v);
                System.out.println("Guardado: " + v.GetTitulo());
            }
            System.out.println("\nSe han guardado correctamente " + listaVideojuegos.size() + " videojuegos.");
        } catch (IOException e) {
            System.out.println("Error al guardar los videojuegos: " + e.getMessage());
        }
    }
}
