package com.udc.redaeroportuaria.modelo;

import java.util.Objects;

/**
 * Representa la entidad del mundo real de un aeropuerto identificado por su codigo IATA.
 */
public class Aeropuerto {

    private final String codigoIata;
    private String nombre;
    private final String ciudad;
    private final String pais;
    private boolean internacional;

    public Aeropuerto(String codigoIata, String nombre, String ciudad, String pais, boolean internacional) {
        this.codigoIata = normalizarTextoRequerido(codigoIata, "codigo IATA").toUpperCase();
        this.nombre = normalizarTextoRequerido(nombre, "nombre del aeropuerto");
        this.ciudad = normalizarTextoRequerido(ciudad, "ciudad");
        this.pais = normalizarTextoRequerido(pais, "pais");
        this.internacional = internacional;
    }

    private static String normalizarTextoRequerido(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede ser nulo ni vacio.");
        }
        return valor.trim();
    }

    public String getCodigoIata() {
        return codigoIata;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = normalizarTextoRequerido(nombre, "nombre del aeropuerto");
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getPais() {
        return pais;
    }

    public boolean isInternacional() {
        return internacional;
    }

    public void setInternacional(boolean internacional) {
        this.internacional = internacional;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Aeropuerto otro)) {
            return false;
        }
        return codigoIata.equals(otro.codigoIata);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoIata);
    }

    @Override
    public String toString() {
        String alcance = internacional ? "Internacional" : "Nacional";
        return codigoIata + " - " + nombre + " (" + ciudad + ", " + pais + " | " + alcance + ")";
    }
}
