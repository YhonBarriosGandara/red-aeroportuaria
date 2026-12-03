package com.udc.redaeroportuaria.modelo;

/**
 * Representa los niveles jerarquicos permitidos dentro del arbol geografico aeroportuario.
 */
public enum TipoUbicacion {

    RED_GLOBAL(0, "Red Global"),
    REGION(1, "Region"),
    PAIS(2, "Pais"),
    CIUDAD(3, "Ciudad"),
    AEROPUERTO(4, "Aeropuerto");

    private final int nivelEsperado;
    private final String etiqueta;

    TipoUbicacion(int nivelEsperado, String etiqueta) {
        this.nivelEsperado = nivelEsperado;
        this.etiqueta = etiqueta;
    }

    public int getNivelEsperado() {
        return nivelEsperado;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Verifica si este tipo de ubicacion puede colgar directamente del tipo padre indicado.
     *
     * @param tipoPadre tipo del nodo padre candidato
     * @return true si cumple la transicion jerarquica estricta
     */
    public boolean puedeSerHijoDe(TipoUbicacion tipoPadre) {
        return tipoPadre != null && this.nivelEsperado == tipoPadre.nivelEsperado + 1;
    }
}
