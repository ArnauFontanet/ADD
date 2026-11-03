package Ejercicio3;

import java.io.Serializable;

public class Libro implements Serializable {
    private String titulo;
    private int paginas;
    private String isbn;
    private String editorial;

    public Libro() { //contructor por omision
        titulo = "Default";
        paginas = 100;
        isbn = "0000";
        editorial = "EditorialDefault";
    }

    public Libro(String titulo, int paginas, String isbn, String editorial){
        this.titulo = titulo; // con this referenciamos a la variable de la propia clase
        this.paginas = paginas;
        this.isbn = isbn;
        this.editorial = editorial;
    }

    public String GetTitulo(){return titulo;}
    public int GetPaginas(){return paginas;}
    public String GetISBN(){return isbn;}
    public String GetEditorial(){return editorial;}
    
    @Override
    public String toString() {
        return "Titol: " + titulo + ", Paginas: " + paginas + ", ISBN: " + isbn + ", Editorial: " + editorial;
    }

}
