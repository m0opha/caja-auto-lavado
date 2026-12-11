package cl.cajaAutoLavado.models;

import java.time.LocalDate;

public abstract class Lavado {
    private final String codigo;
    private final String patente;
    private final String tipoVehiculo;
    private final LocalDate fechaIngreso;
    private String clienteRut;
    private String nombreCliente;

    protected Lavado(
        String codigo,
        String patente,
        String tipoVehiculo,
        LocalDate fechaIngreso,
        String clienteRut
    ) {
        this.codigo = codigo;
        this.patente = patente;
        this.tipoVehiculo = tipoVehiculo;
        this.fechaIngreso = fechaIngreso;
        this.clienteRut = clienteRut;
    }

    public abstract String getTipoLavado();
    public abstract int calcularCostoLavado();
    public abstract String getDetalleServicio();

    public int calcularPrecioFinal() {
        return calcularCostoLavado();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getPatente() {
        return patente;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }
    public String getClienteRut() {
        return clienteRut;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setClienteRut(String clienteRut) {
        this.clienteRut = clienteRut;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public static boolean patenteValida(String patente) {
        return patente != null && patente.matches("[A-Za-z0-9]{6}");
    }
}

