package cl.cajaAutoLavado.models;

import java.time.LocalDate;

public class LavadoPremium extends Lavado implements Encerable {
    public static final int MAX_NIVEL_PULIDO = 3;

    private static final int COSTO_BASE = 30_000;
    private static final int COSTO_POR_NIVEL_PULIDO = 8_000;
    private static final int COSTO_LAVADO_MOTOR = 10_000;

    private final int pasadasAguaIncluidas;
    private final boolean incluyeAspirado;
    private final String tipoCeraIncluida;
    private final int cantidadAlfombrasIncluidas;
    private int nivelPulido;
    private boolean incluyeLavadoMotor;

    public LavadoPremium(String codigo, String patente, String tipoVehiculo, LocalDate fechaIngreso, String clienteRut, int nivelPulido, boolean incluyeLavadoMotor) {
        this(
            codigo,
            patente,
            tipoVehiculo,
            fechaIngreso,
            clienteRut,
            LavadoBasico.MAX_PASADAS_AGUA,
            true,
            "Pasta",
            LavadoMedio.MAX_ALFOMBRAS,
            nivelPulido,
            incluyeLavadoMotor
        );
    }

    public LavadoPremium(
        String codigo,
        String patente,
        String tipoVehiculo,
        LocalDate fechaIngreso,
        String clienteRut,
        int pasadasAguaIncluidas,
        boolean incluyeAspirado,
        String tipoCeraIncluida,
        int cantidadAlfombrasIncluidas,
        int nivelPulido,
        boolean incluyeLavadoMotor
    ) {
        super(codigo, patente, tipoVehiculo, fechaIngreso, clienteRut);
        this.pasadasAguaIncluidas = pasadasAguaIncluidas;
        this.incluyeAspirado = incluyeAspirado;
        this.tipoCeraIncluida = tipoCeraIncluida;
        this.cantidadAlfombrasIncluidas = cantidadAlfombrasIncluidas;
        this.nivelPulido = nivelPulido;
        this.incluyeLavadoMotor = incluyeLavadoMotor;
    }

    @Override
    public String getTipoLavado() {
        return "Premium";
    }

    @Override
    public int calcularCostoLavado() {
        int costoPulido = nivelPulido * COSTO_POR_NIVEL_PULIDO;
        int costoLavadoMotor = incluyeLavadoMotor ? COSTO_LAVADO_MOTOR : 0;
        return LavadoMedio.calcularCostoConOpciones(
            pasadasAguaIncluidas,
            incluyeAspirado,
            tipoCeraIncluida,
            cantidadAlfombrasIncluidas
        )
            + COSTO_BASE
            + costoPulido
            + costoLavadoMotor;
    }

    @Override
    public String getDetalleServicio() {
        return "Nivel de pulido extra: " + nivelPulido
            + "\nIncluye lavado motor: "
            + (incluyeLavadoMotor ? "Sí" : "No")
            + "\nPasadas de agua extra: " + pasadasAguaIncluidas
            + "\nIncluye aspirado: " + (incluyeAspirado ? "Sí" : "No")
            + "\nCera: " + tipoCeraIncluida
            + "\nAlfombras: " + cantidadAlfombrasIncluidas;
    }

    public int getPasadasAguaIncluidas() {
        return pasadasAguaIncluidas;
    }

    public boolean isIncluyeAspirado() {
        return incluyeAspirado;
    }

    public String getTipoCeraIncluida() {
        return tipoCeraIncluida;
    }

    public int getCantidadAlfombrasIncluidas() {
        return cantidadAlfombrasIncluidas;
    }

    @Override
    public String aplicarCera() {
        return "Encerado premium incluido";
    }

    public int getNivelPulido() {
        return nivelPulido;
    }

    public boolean isIncluyeLavadoMotor() {
        return incluyeLavadoMotor;
    }

    public void setNivelPulido(int nivelPulido) {
        this.nivelPulido = nivelPulido;
    }

    public void setIncluyeLavadoMotor(boolean incluyeLavadoMotor) {
        this.incluyeLavadoMotor = incluyeLavadoMotor;
    }
}