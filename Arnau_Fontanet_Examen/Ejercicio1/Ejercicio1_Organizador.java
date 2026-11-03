package Ejercicio1; 
import java.io.*;
public class Ejercicio1_Organizador {

    static String dirEntrada = "./Ejercicio1/entrada";
    static String dirSalida = "./Ejercicio1/salida";

    public void leerArchivos(){

    }


    public static void moverArchivos(File pathEntrada, File pathSalida, String [] ficheros){
        if(!pathEntrada.isDirectory()){
            System.out.println("No es un directorio.");
            return;
        }
        System.out.println("Es un directorio y su ruta absoluta es: " + pathEntrada.getAbsolutePath());
        System.out.println("Numero de archivos: " + ficheros.length);
        for(String file : ficheros){
            System.out.println(file);
            File f = new File(dirEntrada, file);
            System.out.printf("Es un arxiu? %b, Mida: %d bytes\n", f.isFile(), f.length());
        }       
    }
    public static void main(String[] args){
        File fDirEntrada = new File(dirEntrada);
        File fDirSalida = new File("./Ejercicio1/salida");
        String [] files = fDirEntrada.list();


        moverArchivos(fDirEntrada, fDirSalida, files);

        


        System.out.println("Es un directorio y su ruta absoluta es: " + fDirSalida.getAbsolutePath());
        String [] files1 = fDirSalida.list();
        System.out.println("Numero de archivos: " + files1.length);
        for(String file : files1){
            System.out.println(file);
            File f = new File(dirSalida, file);
            System.out.printf("Es un arxiu? %b, Mida: %d bytes\n", f.isFile(), f.length());
        }
        
    }


}