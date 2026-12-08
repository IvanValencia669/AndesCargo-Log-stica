package com.example.andescargologistica.model;

import java.util.Objects;

public class Cliente {

    private static final String REGEX_RUT = "^\\d{7,8}-[\\dkK]$";
    private static final String REGEX_TELEFONO = "^\\d{9}$";

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().matches(REGEX_RUT)) {
            throw new IllegalArgumentException("El RUT debe tener formato 12345678-9 (sin puntos y con guión).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del cliente no puede estar vacío.");
        }
        String limpio = nombreCompleto.trim();
        if (limpio.length() > 100) {
            throw new IllegalArgumentException("El nombre completo no puede superar los 100 caracteres.");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches(REGEX_TELEFONO)) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cliente otro)) {
            return false;
        }
        if (this.id > 0 && otro.id > 0) {
            return this.id == otro.id;
        }
        return Objects.equals(this.rut, otro.rut);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hashCode(rut);
    }
}
