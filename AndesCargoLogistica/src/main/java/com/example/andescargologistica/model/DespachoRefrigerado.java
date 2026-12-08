package com.example.andescargologistica.model;

public class DespachoRefrigerado extends Despacho {

    public static final String TIPO = "Despacho Refrigerado";
    public static final double TEMP_MINIMA = -20.0;
    public static final double TEMP_MAXIMA = 10.0;

    private static final double COSTO_BASE = 18000;
    private static final double COSTO_POR_KG = 800;
    private static final double RECARGO_CONGELACION = 7000;
    private static final double RECARGO_MONITOREO = 5000;

    private double temperaturaRequerida;
    private boolean monitoreoTermicoActivo;

    public DespachoRefrigerado(String codigo, int idCliente, String descripcionCarga, String ciudadDestino,
                               double pesoKg, double temperaturaRequerida, boolean monitoreoTermicoActivo) {
        super(codigo, idCliente, descripcionCarga, ciudadDestino, pesoKg);
        setTemperaturaRequerida(temperaturaRequerida);
        this.monitoreoTermicoActivo = monitoreoTermicoActivo;
    }

    public DespachoRefrigerado(String codigo, Cliente cliente, String descripcionCarga, String ciudadDestino,
                               double pesoKg, double temperaturaRequerida, boolean monitoreoTermicoActivo) {
        super(codigo, cliente, descripcionCarga, ciudadDestino, pesoKg);
        setTemperaturaRequerida(temperaturaRequerida);
        this.monitoreoTermicoActivo = monitoreoTermicoActivo;
    }

    public double getTemperaturaRequerida() {
        return temperaturaRequerida;
    }

    public void setTemperaturaRequerida(double temperaturaRequerida) {
        if (temperaturaRequerida < TEMP_MINIMA || temperaturaRequerida > TEMP_MAXIMA) {
            throw new IllegalArgumentException("La temperatura requerida debe estar entre -20 y 10 °C.");
        }
        this.temperaturaRequerida = temperaturaRequerida;
    }

    public boolean isMonitoreoTermicoActivo() {
        return monitoreoTermicoActivo;
    }

    public void setMonitoreoTermicoActivo(boolean monitoreoTermicoActivo) {
        this.monitoreoTermicoActivo = monitoreoTermicoActivo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoTotal() {
        double total = COSTO_BASE + (COSTO_POR_KG * getPesoKg());
        if (temperaturaRequerida < 0) {
            total += RECARGO_CONGELACION;
        }
        if (monitoreoTermicoActivo) {
            total += RECARGO_MONITOREO;
        }
        return total;
    }

    @Override
    public String obtenerInstruccionBodega() {
        String camara = temperaturaRequerida < 0
                ? "Cámara de congelación a " + temperaturaRequerida + " °C"
                : "Cámara de refrigeración a " + temperaturaRequerida + " °C";
        String sensor = monitoreoTermicoActivo
                ? " | Activar sensor de monitoreo térmico continuo."
                : " | Control térmico estándar en despacho.";
        return camara + sensor;
    }
}