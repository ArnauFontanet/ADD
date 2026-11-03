import java.io.Serializable;

public class Animal implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String especie;
    private int edad;
    private String habitat;

    // Constructor por defecto
    public Animal() {
        this.nombre = "";
        this.especie = "";
        this.edad = 0;
        this.habitat = "";
    }

    // Constructor con parametros
    public Animal(String nombre, String especie, int edad, String habitat) {
        this.nombre = nombre;
        this.especie = especie;
        this.edad = edad;
        this.habitat = habitat;
    }

    // Getters estilo estudiante (con prefijo Get)
    public String GetNombre() {
        return nombre;
    }

    public String GetEspecie() {
        return especie;
    }

    public int GetEdad() {
        return edad;
    }

    public String GetHabitat() {
        return habitat;
    }

    // Getters estandar (camelCase)
    public String getNombre() {
        return nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public int getEdad() {
        return edad;
    }

    public String getHabitat() {
        return habitat;
    }

    // Setters
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public void setHabitat(String habitat) {
        this.habitat = habitat;
    }

    @Override
    public String toString() {
        return "Animal [Nombre: " + nombre + ", Especie: " + especie + ", Edad: " + edad + " años, Hábitat: " + habitat + "]";
    }
}
