package com.example.andescargologistica.model;

public abstract class Despacho implements Rastreable {

    public static final double PESO_MINIMO = 1.0;
    public static final double PESO_MAXIMO = 500.0;

    public static final String ESTADO_REGISTRADO = "Registrado";
    public static final String ESTADO_EN_TRANSITO = "En tránsito";
    public static final String ESTADO_ENTREGADO = "Entregado";

    private static final String REGEX_CODIGO = "^DSP-\\d{4}$";

    private int id;
    private String codigo;
    private int idCliente;
    private Cliente cliente;
    private String descripcionCarga;
    private String ciudadDestino;
    private double pesoKg;
    private String estado;

    protected Despacho(String codigo, int idCliente, String descripcionCarga, String ciudadDestino, double pesoKg) {
        setCodigo(codigo);
        setIdCliente(idCliente);
        setDescripcionCarga(descripcionCarga);
        setCiudadDestino(ciudadDestino);
        setPesoKg(pesoKg);
        this.estado = ESTADO_REGISTRADO;
    }

    protected Despacho(String codigo, Cliente cliente, String descripcionCarga, String ciudadDestino, double pesoKg) {
        this(codigo, extraerIdCliente(cliente), descripcionCarga, ciudadDestino, pesoKg);
        this.cliente = cliente;
    }

    private static int extraerIdCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente para el despacho.");
        }
        return cliente.getId();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del despacho no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches(REGEX_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener formato DSP-XXXX (ej. DSP-1001).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Debe asociar un cliente válido al despacho.");
        }
        this.idCliente = idCliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
        if (cliente != null && cliente.getId() > 0) {
            this.idCliente = cliente.getId();
        }
    }

    public String getDescripcionCarga() {
        return descripcionCarga;
    }

    public void setDescripcionCarga(String descripcionCarga) {
        if (descripcionCarga == null || descripcionCarga.isBlank()) {
            throw new IllegalArgumentException("La descripción de la carga es obligatoria.");
        }
        String limpia = descripcionCarga.trim();
        if (limpia.length() > 200) {
            throw new IllegalArgumentException("La descripción de la carga no puede superar los 200 caracteres.");
        }
        this.descripcionCarga = limpia;
    }

    public String getCiudadDestino() {
        return ciudadDestino;
    }

    public void setCiudadDestino(String ciudadDestino) {
        if (ciudadDestino == null || ciudadDestino.isBlank()) {
            throw new IllegalArgumentException("La ciudad de destino es obligatoria.");
        }
        String limpia = ciudadDestino.trim();
        if (limpia.length() > 80) {
            throw new IllegalArgumentException("La ciudad de destino no puede superar los 80 caracteres.");
        }
        this.ciudadDestino = limpia;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < PESO_MINIMO || pesoKg > PESO_MAXIMO) {
            throw new IllegalArgumentException("El peso debe estar entre 1 y 500 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!ESTADO_REGISTRADO.equals(estado)
                && !ESTADO_EN_TRANSITO.equals(estado)
                && !ESTADO_ENTREGADO.equals(estado)) {
            throw new IllegalArgumentException("Estado de despacho inválido: " + estado);
        }
        this.estado = estado;
    }

    public boolean puedeAvanzarEstado() {
        return !ESTADO_ENTREGADO.equals(estado);
    }

    public String obtenerSiguienteEstado() {
        if (ESTADO_REGISTRADO.equals(estado)) {
            return ESTADO_EN_TRANSITO;
        }
        if (ESTADO_EN_TRANSITO.equals(estado)) {
            return ESTADO_ENTREGADO;
        }
        throw new IllegalArgumentException("El despacho ya se encuentra en estado Entregado.");
    }

    public abstract String getTipo();

    public abstract double calcularCostoTotal();
}
