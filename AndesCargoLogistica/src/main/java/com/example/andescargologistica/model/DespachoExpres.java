package com.example.andescargologistica.model;

public class DespachoExpres extends Despacho {

    public static final String TIPO = "Despacho Exprés";
    public static final int PLAZO_MINIMO = 2;
    public static final int PLAZO_MAXIMO = 48;

    private static final double COSTO_BASE = 12000;
    private static final double COSTO_POR_KG = 500;
    private static final int LIMITE_PLAZO_URGENTE = 12;
    private static final double RECARGO_URGENTE = 6000;
    private static final double RECARGO_FRAGIL = 4000;

    private int plazoMaxHoras;
    private boolean seguroCargaFragil;

    public DespachoExpres(String codigo, int idCliente, String descripcionCarga, String ciudadDestino,
                          double pesoKg, int plazoMaxHoras, boolean seguroCargaFragil) {
        super(codigo, idCliente, descripcionCarga, ciudadDestino, pesoKg);
        setPlazoMaxHoras(plazoMaxHoras);
        this.seguroCargaFragil = seguroCargaFragil;
    }

    public DespachoExpres(String codigo, Cliente cliente, String descripcionCarga, String ciudadDestino,
                          double pesoKg, int plazoMaxHoras, boolean seguroCargaFragil) {
        super(codigo, cliente, descripcionCarga, ciudadDestino, pesoKg);
        setPlazoMaxHoras(plazoMaxHoras);
        this.seguroCargaFragil = seguroCargaFragil;
    }

    public int getPlazoMaxHoras() {
        return plazoMaxHoras;
    }

    public void setPlazoMaxHoras(int plazoMaxHoras) {
        if (plazoMaxHoras < PLAZO_MINIMO || plazoMaxHoras > PLAZO_MAXIMO) {
            throw new IllegalArgumentException("El plazo máximo de entrega debe estar entre 2 y 48 horas.");
        }
        this.plazoMaxHoras = plazoMaxHoras;
    }

    public boolean isSeguroCargaFragil() {
        return seguroCargaFragil;
    }

    public void setSeguroCargaFragil(boolean seguroCargaFragil) {
        this.seguroCargaFragil = seguroCargaFragil;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoTotal() {
        double total = COSTO_BASE + (COSTO_POR_KG * getPesoKg());
        if (plazoMaxHoras <= LIMITE_PLAZO_URGENTE) {
            total += RECARGO_URGENTE;
        }
        if (seguroCargaFragil) {
            total += RECARGO_FRAGIL;
        }
        return total;
    }

    @Override
    public String obtenerInstruccionBodega() {
        String prioridad = plazoMaxHoras <= LIMITE_PLAZO_URGENTE
                ? "Prioridad alta: salida inmediata (plazo máx. " + plazoMaxHoras + " h)"
                : "Prioridad estándar (plazo máx. " + plazoMaxHoras + " h)";
        String manejo = seguroCargaFragil
                ? " | Carga frágil: embalar con protección y ubicar en estiba superior."
                : " | Manejo estándar de bodega.";
        return prioridad + manejo;
    }
}
