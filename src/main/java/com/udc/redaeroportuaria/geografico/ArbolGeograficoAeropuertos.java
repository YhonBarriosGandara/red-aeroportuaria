package com.udc.redaeroportuaria.geografico;

import com.udc.redaeroportuaria.modelo.NodoUbicacion;
import com.udc.redaeroportuaria.modelo.TipoUbicacion;
import java.util.Objects;

/**
 * Arbol general que organiza geograficamente las ubicaciones aeroportuarias
 * desde la raiz global hasta cada aeropuerto individual.
 */
public class ArbolGeograficoAeropuertos {

    public static final String CODIGO_RAIZ = "RED-GLOBAL";

    private final NodoUbicacion raiz;

    public ArbolGeograficoAeropuertos() {
        this.raiz = new NodoUbicacion(CODIGO_RAIZ, "Red Aeroportuaria Global", TipoUbicacion.RED_GLOBAL);
    }

    public NodoUbicacion getRaiz() {
        return raiz;
    }

    /**
     * Registra una nueva ubicacion debajo del nodo padre indicado.
     *
     * @param padre nodo padre destino dentro del arbol
     * @param nuevaUbicacion nodo nuevo a incorporar
     * @return true si se inserto correctamente; false si el padre no existe en el arbol o el codigo esta duplicado
     */
    public boolean registrarUbicacion(NodoUbicacion padre, NodoUbicacion nuevaUbicacion) {
        Objects.requireNonNull(nuevaUbicacion, "La nueva ubicacion no puede ser nula.");
        if (padre == null) {
            return false;
        }

        NodoUbicacion padreEnArbol = buscarUbicacion(padre.getCodigo());
        if (padreEnArbol == null) {
            return false;
        }

        if (!nuevaUbicacion.getTipo().puedeSerHijoDe(padreEnArbol.getTipo())) {
            throw new IllegalArgumentException(
                    "Jerarquia invalida: un nodo de tipo " + nuevaUbicacion.getTipo().getEtiqueta()
                            + " no puede depender directamente de " + padreEnArbol.getTipo().getEtiqueta() + "."
            );
        }

        if (buscarUbicacion(nuevaUbicacion.getCodigo()) != null) {
            return false;
        }

        padreEnArbol.agregarHijo(nuevaUbicacion);
        return true;
    }

    /**
     * Sobrecarga utilitaria para registrar una ubicacion indicando el codigo del padre.
     */
    public boolean registrarUbicacion(String codigoPadre, NodoUbicacion nuevaUbicacion) {
        NodoUbicacion padre = buscarUbicacion(codigoPadre);
        return registrarUbicacion(padre, nuevaUbicacion);
    }

    /**
     * Busca una ubicacion dentro de todo el arbol a partir de su codigo identificador.
     *
     * @param codigo identificador de la ubicacion o codigo IATA
     * @return el nodo encontrado o null si no existe
     */
    public NodoUbicacion buscarUbicacion(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        return buscarRecursivo(raiz, codigoNormalizado);
    }

    private NodoUbicacion buscarRecursivo(NodoUbicacion actual, String codigoNormalizado) {
        if (actual.getCodigo().equals(codigoNormalizado)) {
            return actual;
        }
        for (NodoUbicacion hijo : actual.getHijos()) {
            NodoUbicacion encontrado = buscarRecursivo(hijo, codigoNormalizado);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;
    }

    /**
     * Cuenta el total de nodos del arbol incluyendo la raiz global.
     */
    public int contarNodos() {
        return contarRecursivo(raiz);
    }

    /**
     * Cuenta las ubicaciones geograficas reales registradas por debajo de la raiz global.
     */
    public int contarUbicacionesReales() {
        return contarNodos() - 1;
    }

    private int contarRecursivo(NodoUbicacion actual) {
        int total = 1;
        for (NodoUbicacion hijo : actual.getHijos()) {
            total += contarRecursivo(hijo);
        }
        return total;
    }
}
