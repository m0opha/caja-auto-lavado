package cl.cajaAutoLavado.models;

public class Cliente {
    private final String rut;
    private final String nombre;
    private final String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }
}
