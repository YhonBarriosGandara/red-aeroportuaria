package com.udc.redaeroportuaria.conexiones;

import java.util.Objects;

/**
 * Representa una arista dirigida y ponderada entre un aeropuerto de origen
 * y un aeropuerto de destino, cuyo peso es la distancia en kilometros.
 */
public class ConexionAerea {

    private final String codigoOrigen;
    private final String codigoDestino;
    private final double distanciaKilometros;

    public ConexionAerea(String codigoOrigen, String codigoDestino, double distanciaKilometros) {
        this.codigoOrigen = normalizarCodigo(codigoOrigen, "codigo de origen");
        this.codigoDestino = normalizarCodigo(codigoDestino, "codigo de destino");
        if (this.codigoOrigen.equals(this.codigoDestino)) {
            throw new IllegalArgumentException("El aeropuerto de origen y destino no pueden ser iguales.");
        }
        if (Double.isNaN(distanciaKilometros) || Double.isInfinite(distanciaKilometros) || distanciaKilometros <= 0) {
            throw new IllegalArgumentException("La distancia en kilometros debe ser un numero mayor a cero.");
        }
        this.distanciaKilometros = distanciaKilometros;
    }

    private static String normalizarCodigo(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede ser nulo ni vacio.");
        }
        return valor.trim().toUpperCase();
    }

    public String getCodigoOrigen() {
        return codigoOrigen;
    }

    public String getCodigoDestino() {
        return codigoDestino;
    }

    public double getDistanciaKilometros() {
        return distanciaKilometros;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConexionAerea otra)) {
            return false;
        }
        return codigoOrigen.equals(otra.codigoOrigen) && codigoDestino.equals(otra.codigoDestino);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoOrigen, codigoDestino);
    }

    @Override
    public String toString() {
        return codigoOrigen + " -> " + codigoDestino + " (" + String.format("%.1f", distanciaKilometros) + " km)";
    }
}
