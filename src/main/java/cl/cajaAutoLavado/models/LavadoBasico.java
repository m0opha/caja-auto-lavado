package cl.cajaAutoLavado.models;

import java.time.LocalDate;

public class LavadoBasico extends Lavado {
    public static final int MAX_PASADAS_AGUA = 3;

    private static final int COSTO_BASE = 6000;
    private static final int COSTO_POR_PASADA = 1000;
    private static final int COSTO_ASPIRADO = 2000;

    private int pasadasAgua;
    private boolean incluyeAspirado;

    public LavadoBasico(String codigo, String patente, String tipoVehiculo, LocalDate fechaIngreso,String clienteRut, int pasadasAgua, boolean incluyeAspirado) {
        super(codigo, patente, tipoVehiculo, fechaIngreso,clienteRut);
        this.pasadasAgua = pasadasAgua;
        this.incluyeAspirado = incluyeAspirado;
    }

    @Override
    public String getTipoLavado() {
        return "Básico";
    }

    @Override
    public int calcularCostoLavado() {
        return calcularCostoConOpciones(pasadasAgua, incluyeAspirado);
    }

    static int calcularCostoConOpciones(int pasadasAgua, boolean incluyeAspirado) {
        int costoPasadas = pasadasAgua * COSTO_POR_PASADA;
        int costoAspirado = incluyeAspirado ? COSTO_ASPIRADO : 0;
        return COSTO_BASE + costoPasadas + costoAspirado;
    }

    public static int calcularCostoMaximo() {
        return calcularCostoConOpciones(MAX_PASADAS_AGUA, true);
    }

    @Override
    public String getDetalleServicio() {
        return "Pasadas de agua extra: " + pasadasAgua
            + "\nIncluye aspirado: " + (incluyeAspirado ? "Sí" : "No");
    }

    public int getPasadasAgua() {
        return pasadasAgua;
    }

    public boolean isIncluyeAspirado() {
        return incluyeAspirado;
    }

    public void setPasadasAgua(int pasadasAgua) {
        this.pasadasAgua = pasadasAgua;
    }

    public void setIncluyeAspirado(boolean incluyeAspirado) {
        this.incluyeAspirado = incluyeAspirado;
    }
}

