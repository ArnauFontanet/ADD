import java.io.Serializable;

public class Libro implements Serializable {
    private static final long serialVersionUID = 1L;

    private String titulo;
    private int paginas;
    private String isbn;
    private String editorial;

    // Constructor por defecto
    public Libro() {
    }

    // Constructor con parámetros
    public Libro(String titulo, int paginas, String isbn, String editorial) {
        this.titulo = titulo;
        this.paginas = paginas;
        this.isbn = isbn;
        this.editorial = editorial;
    }

    // Getters estilo estándar
    public String getTitulo() {
        return titulo;
    }

    public int getPaginas() {
        return paginas;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getEditorial() {
        return editorial;
    }

    // Getters estilo PascalCase (GetTitulo, GetPaginas, GetISBN, GetEditorial)
    public String GetTitulo() {
        return titulo;
    }

    public int GetPaginas() {
        return paginas;
    }

    public String GetISBN() {
        return isbn;
    }

    public String GetEditorial() {
        return editorial;
    }

    // Setters
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setPaginas(int paginas) {
        this.paginas = paginas;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    @Override
    public String toString() {
        return "Título: " + titulo + " | Editorial: " + editorial + " | Páginas: " + paginas + " | ISBN: " + isbn;
    }
}
