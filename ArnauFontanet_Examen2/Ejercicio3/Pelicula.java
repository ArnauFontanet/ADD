package Ejercicio3;
import java.io.Serializable;

public class Pelicula implements Serializable {
    private static final long serialVersionUID = 1L;

    private String titol;
    private int duracio;
    private int any;
    private String genere;

    public Pelicula() {
    }

    public Pelicula(String titol, int duracio, int any, String genere) {
        this.titol = titol;
        this.duracio = duracio;
        this.any = any;
        this.genere = genere;
    }

    public String getTitol() {
        return titol;
    }

    public int getDuracio() {
        return duracio;
    }

    public int getAny() {
        return any;
    }

    public String getGenere() {
        return genere;
    }

    public void setTitol(String titol) {
        this.titol = titol;
    }

    public void setDuracio(int duracio) {
        this.duracio = duracio;
    }

    public void setAny(int any) {
        this.any = any;
    }

    public void setGenere(String genere) {
        this.genere = genere;
    }

    @Override
    public String toString() {
        return "Título: " + titol + " | Genere: " + genere + " | Duracio: " + duracio + " | Any: " + any;
    }
}
