package Ejercicio3;
import java.io.*;
import java.util.*;
public class Ejercicio3_GuardarLibros {
    static Scanner sc = new Scanner(System.in);

    static void GuardarLibro(){
        File dir = new File("./Ejercicio3/salida");
        dir.mkdir();
        File fichero = new File(dir, "./Ejercicio3/salida/libros.dat");
        try{
            fichero.createNewFile();
        } catch (Exception e) {
            System.out.println("Error al crear los archivos: " + e.getMessage());
        }
        //NOSE COM FER-HO PERO NOMES EM GUARDA UN NOMES EM GUARDA EL ULTIM QUE POSO HE PROBAT DE POSARHO DINS PERO NO HI HA MANERA POL NO TINC NI IDEA NO EM SURT RE
        Libro libros[];
        for(int i = 0; i < 5; i++){
            System.out.println("Dime el titulo, paginas, isbn, editorial");
            String titulo;
            int paginas;
            String isbn;
            String editorial;
            titulo = sc.nextLine();
            paginas = Integer.parseInt(sc.nextLine());
            isbn = sc.nextLine();
            editorial = sc.nextLine();

            Libro libro1 = new Libro(titulo, paginas, isbn, editorial);

            try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(new File("./Ejercicio3/salida/libros.dat")))){
               oos.writeObject(libro1);
            }catch(IOException e){
                System.err.println("Error: " + e.getMessage());
            }
            try{
          BufferedWriter bw = new BufferedWriter(new FileWriter("./Ejercicio3/libros.dat"));
        }catch(IOException e){
            System.err.println("Error: " + e.getMessage());
        }

        }  

        

    
    }
public static void main(String[] args) {
        GuardarLibro();
    }
}