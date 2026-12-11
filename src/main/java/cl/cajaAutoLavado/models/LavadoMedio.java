package cl.cajaAutoLavado.models;

import java.time.LocalDate;

public class LavadoMedio extends Lavado implements Encerable {
    public static final int MAX_ALFOMBRAS = 3;

    private static final int COSTO_BASE = 15000;
    private static final int COSTO_CERA_PASTA = 3000;
    private static final int COSTO_POR_ALFOMBRA = 1000;

    private final int pasadasAguaIncluidas;
    private final boolean incluyeAspirado;
    private String tipoCera;
    private int cantidadAlfombras;

    public LavadoMedio(String codigo, String patente, String tipoVehiculo, LocalDate fechaIngreso, String clienteRut, String tipoCera, int cantidadAlfombras) {
        this(
            codigo,
            patente,
            tipoVehiculo,
            fechaIngreso,
            clienteRut,
            LavadoBasico.MAX_PASADAS_AGUA,
            true,
            tipoCera,
            cantidadAlfombras
        );
    }

    public LavadoMedio(
        String codigo,
        String patente,
        String tipoVehiculo,
        LocalDate fechaIngreso,
        String clienteRut,
        int pasadasAguaIncluidas,
        boolean incluyeAspirado,
        String tipoCera,
        int cantidadAlfombras
    ) {
        super(codigo, patente, tipoVehiculo, fechaIngreso, clienteRut);
        this.pasadasAguaIncluidas = pasadasAguaIncluidas;
        this.incluyeAspirado = incluyeAspirado;
        this.tipoCera = tipoCera;
        this.cantidadAlfombras = cantidadAlfombras;
    }

    @Override
    public String getTipoLavado() {
        return "Medio";
    }

    @Override
    public int calcularCostoLavado() {
        return calcularCostoConOpciones(
            pasadasAguaIncluidas,
            incluyeAspirado,
            tipoCera,
            cantidadAlfombras
        );
    }

    static int calcularCostoConOpciones(
        int pasadasAgua,
        boolean incluyeAspirado,
        String tipoCera,
        int cantidadAlfombras
    ) {
        int costoCera = "Pasta".equals(tipoCera) ? COSTO_CERA_PASTA : 0;
        int costoAlfombras = cantidadAlfombras * COSTO_POR_ALFOMBRA;
        return LavadoBasico.calcularCostoConOpciones(pasadasAgua, incluyeAspirado)
            + COSTO_BASE
            + costoCera
            + costoAlfombras;
    }

    public static int calcularCostoMaximo() {
        return calcularCostoConOpciones(
            LavadoBasico.MAX_PASADAS_AGUA,
            true,
            "Pasta",
            MAX_ALFOMBRAS
        );
    }

    @Override
    public String getDetalleServicio() {
        return "Pasadas de agua extra: " + pasadasAguaIncluidas
            + "\nAspirado: " + (incluyeAspirado ? "incluido" : "no incluido")
            + "\nCera: " + tipoCera
            + "\nAlfombras: " + cantidadAlfombras;
    }

    public int getPasadasAguaIncluidas() {
        return pasadasAguaIncluidas;
    }

    public boolean isIncluyeAspirado() {
        return incluyeAspirado;
    }

    public String getTipoCera() {
        return tipoCera;
    }

    public int getCantidadAlfombras() {
        return cantidadAlfombras;
    }

    @Override
    public String aplicarCera() {
        return "Aplicación de cera " + tipoCera;
    }

    public void setTipoCera(String tipoCera) {
        this.tipoCera = tipoCera;
    }

    public void setCantidadAlfombras(int cantidadAlfombras) {
        this.cantidadAlfombras = cantidadAlfombras;
    }

}
