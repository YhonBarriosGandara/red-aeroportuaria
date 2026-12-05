package com.udc.redaeroportuaria.conexiones;

import com.udc.redaeroportuaria.modelo.Aeropuerto;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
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
     * Calcula la ruta con menor cantidad de conexiones (tramos/escalas) entre dos aeropuertos
     * utilizando busqueda en amplitud (BFS) y acumulando su distancia real en kilometros.
     */
    public ResultadoRuta consultarRutaMenosEscalas(String origen, String destino) {
        String codOrigen = normalizarCodigo(origen);
        String codDestino = normalizarCodigo(destino);
        ResultadoRuta validacion = validarConsultaRuta(codOrigen, codDestino);
        if (validacion != null) {
            return validacion;
        }

        Queue<String> cola = new ArrayDeque<>();
        Set<String> visitados = new HashSet<>();
        Map<String, String> predecesores = new HashMap<>();

        visitados.add(codOrigen);
        cola.offer(codOrigen);
        boolean encontrado = false;

        while (!cola.isEmpty() && !encontrado) {
            String actual = cola.poll();
            for (ConexionAerea conexion : adyacencias.get(actual)) {
                String vecino = conexion.getCodigoDestino();
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    predecesores.put(vecino, actual);
                    if (vecino.equals(codDestino)) {
                        encontrado = true;
                        break;
                    }
                    cola.offer(vecino);
                }
            }
        }

        if (!encontrado) {
            return ResultadoRuta.noEncontrada(
                    "No existe una ruta aerea conectada desde " + codOrigen + " hasta " + codDestino + "."
            );
        }

        List<String> camino = reconstruirCamino(predecesores, codOrigen, codDestino);
        double distanciaTotal = calcularDistanciaCamino(camino);
        return ResultadoRuta.encontrada(camino, distanciaTotal, "Ruta con menor numero de conexiones (BFS)");
    }

    /**
     * Calcula la ruta de menor distancia acumulada en kilometros entre dos aeropuertos
     * aplicando el algoritmo de Dijkstra sobre las conexiones dirigidas ponderadas.
     */
    public ResultadoRuta calcularRutaMasCorta(String origen, String destino) {
        String codOrigen = normalizarCodigo(origen);
        String codDestino = normalizarCodigo(destino);
        ResultadoRuta validacion = validarConsultaRuta(codOrigen, codDestino);
        if (validacion != null) {
            return validacion;
        }

        Map<String, Double> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();
        Set<String> procesados = new HashSet<>();
        PriorityQueue<DistanciaAeropuerto> colaPrioridad = new PriorityQueue<>();

        for (String codigo : aeropuertos.keySet()) {
            distancias.put(codigo, Double.POSITIVE_INFINITY);
        }
        distancias.put(codOrigen, 0.0);
        colaPrioridad.offer(new DistanciaAeropuerto(codOrigen, 0.0));

        while (!colaPrioridad.isEmpty()) {
            DistanciaAeropuerto actual = colaPrioridad.poll();
            String codigoActual = actual.codigoIata;
            if (procesados.contains(codigoActual)) {
                continue;
            }
            if (codigoActual.equals(codDestino)) {
                break;
            }
            procesados.add(codigoActual);

            for (ConexionAerea conexion : adyacencias.get(codigoActual)) {
                String vecino = conexion.getCodigoDestino();
                if (procesados.contains(vecino)) {
                    continue;
                }
                double nuevaDistancia = distancias.get(codigoActual) + conexion.getDistanciaKilometros();
                if (nuevaDistancia < distancias.get(vecino)) {
                    distancias.put(vecino, nuevaDistancia);
                    predecesores.put(vecino, codigoActual);
                    colaPrioridad.offer(new DistanciaAeropuerto(vecino, nuevaDistancia));
                }
            }
        }

        double distanciaFinal = distancias.get(codDestino);
        if (Double.isInfinite(distanciaFinal) || !predecesores.containsKey(codDestino)) {
            return ResultadoRuta.noEncontrada(
                    "No existe una ruta aerea conectada desde " + codOrigen + " hasta " + codDestino + "."
            );
        }

        List<String> camino = reconstruirCamino(predecesores, codOrigen, codDestino);
        return ResultadoRuta.encontrada(camino, distanciaFinal, "Ruta optima por menor distancia (Dijkstra)");
    }

    private ResultadoRuta validarConsultaRuta(String codOrigen, String codDestino) {
        if (codOrigen == null || codDestino == null
                || !aeropuertos.containsKey(codOrigen) || !aeropuertos.containsKey(codDestino)) {
            return ResultadoRuta.noEncontrada("Uno o ambos aeropuertos no estan registrados en la red.");
        }
        if (codOrigen.equals(codDestino)) {
            return ResultadoRuta.encontrada(List.of(codOrigen), 0.0, "El origen y el destino coinciden.");
        }
        return null;
    }

    private List<String> reconstruirCamino(Map<String, String> predecesores, String origen, String destino) {
        List<String> camino = new ArrayList<>();
        String paso = destino;
        while (paso != null) {
            camino.add(paso);
            if (paso.equals(origen)) {
                break;
            }
            paso = predecesores.get(paso);
        }
        Collections.reverse(camino);
        return camino;
    }

    private double calcularDistanciaCamino(List<String> camino) {
        double suma = 0.0;
        for (int i = 0; i < camino.size() - 1; i++) {
            String u = camino.get(i);
            String v = camino.get(i + 1);
            for (ConexionAerea conexion : adyacencias.get(u)) {
                if (conexion.getCodigoDestino().equals(v)) {
                    suma += conexion.getDistanciaKilometros();
                    break;
                }
            }
        }
        return suma;
    }

    private static final class DistanciaAeropuerto implements Comparable<DistanciaAeropuerto> {
        private final String codigoIata;
        private final double distanciaAcumulada;

        private DistanciaAeropuerto(String codigoIata, double distanciaAcumulada) {
            this.codigoIata = codigoIata;
            this.distanciaAcumulada = distanciaAcumulada;
        }

        @Override
        public int compareTo(DistanciaAeropuerto otro) {
            return Double.compare(this.distanciaAcumulada, otro.distanciaAcumulada);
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
