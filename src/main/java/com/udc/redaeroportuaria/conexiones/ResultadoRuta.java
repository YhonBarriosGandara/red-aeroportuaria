package com.udc.redaeroportuaria.conexiones;

import java.util.Collections;
import java.util.List;

/**
 * Encapsula el resultado de una busqueda de ruta entre aeropuertos,
 * indicando la secuencia de codigos IATA, su distancia acumulada y si hubo camino.
 */
public class ResultadoRuta {

    private final List<String> aeropuertos;
    private final double distanciaTotalKilometros;
    private final boolean rutaEncontrada;
    private final String detalle;

    private ResultadoRuta(
            List<String> aeropuertos,
            double distanciaTotalKilometros,
            boolean rutaEncontrada,
            String detalle
    ) {
        this.aeropuertos = aeropuertos != null ? List.copyOf(aeropuertos) : Collections.emptyList();
        this.distanciaTotalKilometros = distanciaTotalKilometros;
        this.rutaEncontrada = rutaEncontrada;
        this.detalle = detalle != null ? detalle : "";
    }

    public static ResultadoRuta encontrada(List<String> aeropuertos, double distanciaTotalKilometros, String detalle) {
        return new ResultadoRuta(aeropuertos, distanciaTotalKilometros, true, detalle);
    }

    public static ResultadoRuta noEncontrada(String detalle) {
        return new ResultadoRuta(Collections.emptyList(), 0.0, false, detalle);
    }

    public List<String> getAeropuertos() {
        return aeropuertos;
    }

    public double getDistanciaTotalKilometros() {
        return distanciaTotalKilometros;
    }

    public boolean isRutaEncontrada() {
        return rutaEncontrada;
    }

    public String getDetalle() {
        return detalle;
    }

    public int getCantidadTramos() {
        return Math.max(0, aeropuertos.size() - 1);
    }

    public int getCantidadEscalas() {
        return Math.max(0, aeropuertos.size() - 2);
    }

    public String formatearRuta() {
        if (!rutaEncontrada) {
            return "Sin ruta disponible: " + detalle;
        }
        String recorrido = String.join(" -> ", aeropuertos);
        return "Ruta encontrada: " + recorrido
                + " | Tramos: " + getCantidadTramos()
                + " | Escalas: " + getCantidadEscalas()
                + " | Distancia acumulada: " + String.format("%.1f", distanciaTotalKilometros) + " km";
    }
}
