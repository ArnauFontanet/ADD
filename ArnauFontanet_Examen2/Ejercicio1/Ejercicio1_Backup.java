package Ejercicio1;
import java.io.File;
import java.io.IOException;

public class Ejercicio1_Backup {

    public static void main(String[] args) {
        try {
            File dirEntrada = new File("./Ejercicio1/Backup");
            if (!dirEntrada.exists()) {
                dirEntrada.mkdirs();
            }

            String[] ficherosIniciales = {
                "tema1.txt",
                "tema2.txt",
                "foto.png",
                "horario.csv",
                "apuntes.pdf",
                "readme"
            };

            for (String nombre : ficherosIniciales) {
                File f = new File(dirEntrada, nombre);
                if (!f.exists()) {
                    String n = f.getName();
                    File fichero = new File (dirEntrada, ("copia_" + n));
                    File[] fitxers = dirEntrada.listFiles();
                    if(n.equalsIgnoreCase("tema1.txt")){
                        fichero.createNewFile();
                    }
                    else if(n.equalsIgnoreCase("tema2.txt")){
                        fichero.createNewFile();
                    }
                    else if(n.equalsIgnoreCase("horario.csv")){
                        fichero.createNewFile();
                    }
                    
                }
                
            }

            System.out.println("Estructura inicial creada correctamente en: " + dirEntrada.getPath());
            String[] f1 = dirEntrada.list();
            System.out.println("Creats: " + f1.length + " | Ignorats: " + (6 - f1.length) );


        }catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }
    }
}
