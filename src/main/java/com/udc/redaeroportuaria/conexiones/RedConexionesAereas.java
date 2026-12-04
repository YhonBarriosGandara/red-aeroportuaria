package com.udc.redaeroportuaria.conexiones;

import com.udc.redaeroportuaria.modelo.Aeropuerto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Grafo dirigido y ponderado que administra las conexiones aereas entre aeropuertos
 * mediante una lista de adyacencia y un catalogo de vertices por codigo IATA.
 */
public class RedConexionesAereas {

    private final Map<String, Aeropuerto> aeropuertos;
    private final Map<String, List<ConexionAerea>> adyacencias;

    public RedConexionesAereas() {
        this.aeropuertos = new LinkedHashMap<>();
        this.adyacencias = new LinkedHashMap<>();
    }

    /**
     * Registra un aeropuerto como vertice dentro de la red de conexiones.
     *
     * @param aeropuerto entidad aeropuerto a incorporar
     * @return true si fue registrado; false si ya existia un aeropuerto con el mismo codigo IATA
     */
    public boolean registrarAeropuerto(Aeropuerto aeropuerto) {
        Objects.requireNonNull(aeropuerto, "El aeropuerto no puede ser nulo.");
        String codigo = aeropuerto.getCodigoIata();
        if (aeropuertos.containsKey(codigo)) {
            return false;
        }
        aeropuertos.put(codigo, aeropuerto);
        adyacencias.put(codigo, new ArrayList<>());
        return true;
    }

    /**
     * Consulta un aeropuerto registrado a partir de su codigo IATA.
     */
    public Aeropuerto consultarAeropuerto(String codigoIata) {
        String codigo = normalizarCodigo(codigoIata);
        return codigo != null ? aeropuertos.get(codigo) : null;
    }

    /**
     * Verifica si un aeropuerto esta registrado como vertice en el grafo.
     */
    public boolean existeAeropuerto(String codigoIata) {
        String codigo = normalizarCodigo(codigoIata);
        return codigo != null && aeropuertos.containsKey(codigo);
    }

    /**
     * Retorna una vista inmutable de los aeropuertos registrados en la red.
     */
    public Map<String, Aeropuerto> obtenerAeropuertos() {
        return Collections.unmodifiableMap(aeropuertos);
    }

    public int contarAeropuertos() {
        return aeropuertos.size();
    }

    public int contarConexiones() {
        int total = 0;
        for (List<ConexionAerea> lista : adyacencias.values()) {
            total += lista.size();
        }
        return total;
    }

    protected static String normalizarCodigo(String codigoIata) {
        if (codigoIata == null || codigoIata.isBlank()) {
            return null;
        }
        return codigoIata.trim().toUpperCase();
    }
}
