package Ejercicio3;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.RandomAccessFile;

public class Ejercicio3_LeerLibros {
    public static void main(String[] args) {
        File fitxer = new File("./Ejercicio3/salida/libros.dat");

        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fitxer))){
            while(true){
                Libro p = (Libro) ois.readObject();
                System.out.println("Nombre: " + p.GetTitulo() + " | Paginas: " + p.GetPaginas() + " | ISBN: " + p.GetISBN() + " | Editorial: " + p.GetEditorial());
            }
        }
        catch(EOFException e){
            System.out.println("Fin de archivo.");
        }
        catch(IOException | ClassNotFoundException e){
            System.out.println("Error: " + e.getMessage());
        }
    }
}
