package proyecto.recetas.logica;

import java.io.Serializable;

public class Etiqueta implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;

    public Etiqueta(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}