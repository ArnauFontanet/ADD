import java.io.Serializable;

public class Videojuego implements Serializable {
    private static final long serialVersionUID = 1L;

    private String titulo;
    private String genero;
    private int anyo;
    private String plataforma;

    // Constructor por omisión
    public Videojuego() {
        this.titulo = "Sin título";
        this.genero = "Desconocido";
        this.anyo = 2000;
        this.plataforma = "PC";
    }

    // Constructor con todos los parámetros
    public Videojuego(String titulo, String genero, int anyo, String plataforma) {
        this.titulo = titulo;
        this.genero = genero;
        this.anyo = anyo;
        this.plataforma = plataforma;
    }

    // Getters con prefijo Get
    public String GetTitulo() {
        return titulo;
    }

    public String GetGenero() {
        return genero;
    }

    public int GetAnyo() {
        return anyo;
    }

    public String GetPlataforma() {
        return plataforma;
    }

    // Getters estándar adicionales
    public String getTitulo() {
        return titulo;
    }

    public String getGenero() {
        return genero;
    }

    public int getAnyo() {
        return anyo;
    }

    public String getPlataforma() {
        return plataforma;
    }

    // Setters
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public void setAnyo(int anyo) {
        this.anyo = anyo;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    @Override
    public String toString() {
        return "Título: " + titulo + " | Género: " + genero + " | Año: " + anyo + " | Plataforma: " + plataforma;
    }
}
