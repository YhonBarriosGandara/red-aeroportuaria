package com.udc.redaeroportuaria.conexiones;

import com.udc.redaeroportuaria.modelo.Aeropuerto;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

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
     * Retira un aeropuerto de la red y limpia todas las conexiones salientes y entrantes
     * que dependian de el para mantener la consistencia del grafo.
     *
     * @param codigoIata codigo IATA del aeropuerto a retirar
     * @return true si existia y fue retirado; false si no estaba registrado
     */
    public boolean retirarAeropuerto(String codigoIata) {
        String codigo = normalizarCodigo(codigoIata);
        if (codigo == null || !aeropuertos.containsKey(codigo)) {
            return false;
        }
        aeropuertos.remove(codigo);
        adyacencias.remove(codigo);

        for (List<ConexionAerea> conexionesSalientes : adyacencias.values()) {
            Iterator<ConexionAerea> iterador = conexionesSalientes.iterator();
            while (iterador.hasNext()) {
                if (iterador.next().getCodigoDestino().equals(codigo)) {
                    iterador.remove();
                }
            }
        }
        return true;
    }

    /**
     * Registra una conexion aerea dirigida y ponderada entre dos aeropuertos existentes.
     *
     * @param conexion conexion aerea origen -> destino con distancia en km
     * @return true si se registro; false si falta algun aeropuerto o la ruta dirigida ya existe
     */
    public boolean registrarConexion(ConexionAerea conexion) {
        Objects.requireNonNull(conexion, "La conexion aerea no puede ser nula.");
        String origen = conexion.getCodigoOrigen();
        String destino = conexion.getCodigoDestino();
        if (!aeropuertos.containsKey(origen) || !aeropuertos.containsKey(destino)) {
            return false;
        }
        if (existeConexionDirecta(origen, destino)) {
            return false;
        }
        adyacencias.get(origen).add(conexion);
        return true;
    }

    /**
     * Sobrecarga utilitaria para registrar una conexion indicando codigos IATA y distancia.
     */
    public boolean registrarConexion(String origen, String destino, double distanciaKilometros) {
        return registrarConexion(new ConexionAerea(origen, destino, distanciaKilometros));
    }

    /**
     * Elimina una conexion aerea dirigida existente entre origen y destino.
     */
    public boolean eliminarConexion(String origen, String destino) {
        String codOrigen = normalizarCodigo(origen);
        String codDestino = normalizarCodigo(destino);
        if (codOrigen == null || codDestino == null || !adyacencias.containsKey(codOrigen)) {
            return false;
        }
        Iterator<ConexionAerea> iterador = adyacencias.get(codOrigen).iterator();
        while (iterador.hasNext()) {
            if (iterador.next().getCodigoDestino().equals(codDestino)) {
                iterador.remove();
                return true;
            }
        }
        return false;
    }

    /**
     * Retorna las conexiones salientes directas de un aeropuerto.
     */
    public List<ConexionAerea> consultarConexiones(String codigoIata) {
        String codigo = normalizarCodigo(codigoIata);
        if (codigo == null || !adyacencias.containsKey(codigo)) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(adyacencias.get(codigo));
    }

    /**
     * Determina si existe una conexion aerea directa desde origen hacia destino.
     */
    public boolean existeConexionDirecta(String origen, String destino) {
        String codOrigen = normalizarCodigo(origen);
        String codDestino = normalizarCodigo(destino);
        if (codOrigen == null || codDestino == null || !adyacencias.containsKey(codOrigen)) {
            return false;
        }
        for (ConexionAerea conexion : adyacencias.get(codOrigen)) {
            if (conexion.getCodigoDestino().equals(codDestino)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Calcula el grado de salida (vuelos salientes) de un aeropuerto, o -1 si no existe.
     */
    public int calcularGradoSalida(String codigoIata) {
        String codigo = normalizarCodigo(codigoIata);
        if (codigo == null || !adyacencias.containsKey(codigo)) {
            return -1;
        }
        return adyacencias.get(codigo).size();
    }

    /**
     * Calcula el grado de entrada (vuelos entrantes) hacia un aeropuerto, o -1 si no existe.
     */
    public int calcularGradoEntrada(String codigoIata) {
        String codigo = normalizarCodigo(codigoIata);
        if (codigo == null || !aeropuertos.containsKey(codigo)) {
            return -1;
        }
        int entradas = 0;
        for (List<ConexionAerea> conexionesSalientes : adyacencias.values()) {
            for (ConexionAerea conexion : conexionesSalientes) {
                if (conexion.getCodigoDestino().equals(codigo)) {
                    entradas++;
                }
            }
        }
        return entradas;
    }

    /**
     * Ejecuta el recorrido en amplitud (BFS) agrupado por niveles de distancia en saltos
     * respecto al aeropuerto inicial.
     *
     * @param origen codigo IATA del aeropuerto de partida
     * @return mapa ordenado nivel -> lista de codigos IATA alcanzados en ese nivel
     */
    public Map<Integer, List<String>> recorrerPorAmplitudPorNiveles(String origen) {
        String codOrigen = normalizarCodigo(origen);
        if (codOrigen == null || !aeropuertos.containsKey(codOrigen)) {
            return Collections.emptyMap();
        }

        Map<Integer, List<String>> niveles = new LinkedHashMap<>();
        Queue<String> cola = new ArrayDeque<>();
        Set<String> visitados = new HashSet<>();

        visitados.add(codOrigen);
        cola.offer(codOrigen);
        int nivel = 0;

        while (!cola.isEmpty()) {
            int tamanoNivel = cola.size();
            List<String> aeropuertosNivel = new ArrayList<>();
            for (int i = 0; i < tamanoNivel; i++) {
                String actual = cola.poll();
                aeropuertosNivel.add(actual);
                for (ConexionAerea conexion : adyacencias.get(actual)) {
                    String vecino = conexion.getCodigoDestino();
                    if (!visitados.contains(vecino)) {
                        visitados.add(vecino);
                        cola.offer(vecino);
                    }
                }
            }
            niveles.put(nivel, Collections.unmodifiableList(aeropuertosNivel));
            nivel++;
        }
        return Collections.unmodifiableMap(niveles);
    }

    /**
     * Ejecuta el recorrido en amplitud (BFS) desde un aeropuerto origen utilizando una cola.
     */
    public List<String> recorrerPorAmplitud(String origen) {
        Map<Integer, List<String>> niveles = recorrerPorAmplitudPorNiveles(origen);
        List<String> orden = new ArrayList<>();
        for (List<String> aeropuertosNivel : niveles.values()) {
            orden.addAll(aeropuertosNivel);
        }
        return Collections.unmodifiableList(orden);
    }

    /**
     * Ejecuta el recorrido en profundidad (DFS recursivo) desde un aeropuerto origen,
     * explorando cada ruta hasta agotar sus destinos antes de retroceder.
     */
    public List<String> recorrerPorProfundidad(String origen) {
        String codOrigen = normalizarCodigo(origen);
        if (codOrigen == null || !aeropuertos.containsKey(codOrigen)) {
            return Collections.emptyList();
        }
        List<String> orden = new ArrayList<>();
        Set<String> visitados = new HashSet<>();
        recorrerDfsRecursivo(codOrigen, visitados, orden);
        return Collections.unmodifiableList(orden);
    }

    private void recorrerDfsRecursivo(String actual, Set<String> visitados, List<String> orden) {
        visitados.add(actual);
        orden.add(actual);
        for (ConexionAerea conexion : adyacencias.get(actual)) {
            String vecino = conexion.getCodigoDestino();
            if (!visitados.contains(vecino)) {
                recorrerDfsRecursivo(vecino, visitados, orden);
            }
        }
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
