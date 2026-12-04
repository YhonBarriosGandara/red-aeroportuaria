package com.udc.redaeroportuaria.geografico;

import com.udc.redaeroportuaria.modelo.NodoUbicacion;
import com.udc.redaeroportuaria.modelo.TipoUbicacion;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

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
     * Modifica el nombre de una ubicacion existente sin alterar sus enlaces jerarquicos.
     *
     * @param codigo identificador de la ubicacion a modificar
     * @param nuevoNombre nuevo nombre descriptivo
     * @return true si se modifico; false si no existe o corresponde a la raiz global
     */
    public boolean modificarUbicacion(String codigo, String nuevoNombre) {
        NodoUbicacion nodo = buscarUbicacion(codigo);
        if (nodo == null || nodo.getTipo() == TipoUbicacion.RED_GLOBAL) {
            return false;
        }
        nodo.setNombre(nuevoNombre);
        return true;
    }

    /**
     * Elimina una ubicacion hoja aplicando la politica de proteccion jerarquica:
     * impide eliminar la raiz global o nodos que aun tengan descendientes.
     *
     * @param codigo identificador de la ubicacion a retirar
     * @return true si se retiro correctamente; false si no existe, es raiz o tiene hijos
     */
    public boolean eliminarUbicacion(String codigo) {
        NodoUbicacion nodo = buscarUbicacion(codigo);
        if (nodo == null || nodo.getTipo() == TipoUbicacion.RED_GLOBAL || nodo.tieneHijos()) {
            return false;
        }
        NodoUbicacion padre = nodo.getPadre();
        return padre != null && padre.removerHijo(nodo);
    }

    /**
     * Retorna los hijos directos de la ubicacion indicada.
     */
    public List<NodoUbicacion> consultarHijos(String codigo) {
        NodoUbicacion nodo = buscarUbicacion(codigo);
        return nodo != null ? nodo.getHijos() : Collections.emptyList();
    }

    /**
     * Retorna el padre directo de la ubicacion indicada, o null si es la raiz o no existe.
     */
    public NodoUbicacion consultarPadre(String codigo) {
        NodoUbicacion nodo = buscarUbicacion(codigo);
        return nodo != null ? nodo.getPadre() : null;
    }

    /**
     * Calcula el nivel jerarquico de una ubicacion (raiz = 0, hijo = padre + 1).
     *
     * @param codigo identificador de la ubicacion
     * @return nivel de profundidad o -1 si no existe en el arbol
     */
    public int calcularNivel(String codigo) {
        NodoUbicacion actual = buscarUbicacion(codigo);
        if (actual == null) {
            return -1;
        }
        int nivel = 0;
        while (actual.getPadre() != null) {
            nivel++;
            actual = actual.getPadre();
        }
        return nivel;
    }

    /**
     * Calcula la altura completa del arbol medida en aristas (una hoja tiene altura 0).
     */
    public int calcularAltura() {
        return calcularAlturaNodo(raiz);
    }

    /**
     * Calcula la altura del subarbol cuya raiz es la ubicacion indicada.
     *
     * @param codigo identificador de la ubicacion raiz del subarbol
     * @return altura en aristas o -1 si la ubicacion no existe
     */
    public int calcularAlturaSubarbol(String codigo) {
        NodoUbicacion nodo = buscarUbicacion(codigo);
        return nodo != null ? calcularAlturaNodo(nodo) : -1;
    }

    private int calcularAlturaNodo(NodoUbicacion nodo) {
        if (nodo.esHoja()) {
            return 0;
        }
        int maximaAlturaHijo = 0;
        for (NodoUbicacion hijo : nodo.getHijos()) {
            maximaAlturaHijo = Math.max(maximaAlturaHijo, calcularAlturaNodo(hijo));
        }
        return 1 + maximaAlturaHijo;
    }

    /**
     * Ejecuta un recorrido en profundidad (DFS preorden) sobre toda la jerarquia geografica.
     * Visita cada ubicacion y desciende completamente por cada rama antes de pasar a la siguiente.
     */
    public List<NodoUbicacion> recorridoProfundidad() {
        List<NodoUbicacion> visitados = new ArrayList<>();
        recorrerDfsRecursivo(raiz, visitados);
        return Collections.unmodifiableList(visitados);
    }

    private void recorrerDfsRecursivo(NodoUbicacion actual, List<NodoUbicacion> visitados) {
        visitados.add(actual);
        for (NodoUbicacion hijo : actual.getHijos()) {
            recorrerDfsRecursivo(hijo, visitados);
        }
    }

    /**
     * Ejecuta un recorrido por niveles (BFS) utilizando una cola FIFO.
     * Visita primero los niveles superiores cercanos a la raiz antes de descender.
     */
    public List<NodoUbicacion> recorridoPorNiveles() {
        List<NodoUbicacion> visitados = new ArrayList<>();
        Queue<NodoUbicacion> cola = new ArrayDeque<>();
        cola.offer(raiz);

        while (!cola.isEmpty()) {
            NodoUbicacion actual = cola.poll();
            visitados.add(actual);
            for (NodoUbicacion hijo : actual.getHijos()) {
                cola.offer(hijo);
            }
        }
        return Collections.unmodifiableList(visitados);
    }

    /**
     * Genera una representacion textual jerarquica del arbol con ramas visuales y niveles.
     */
    public String representarJerarquia() {
        StringBuilder sb = new StringBuilder();
        sb.append(raiz).append(" (Nivel 0)\n");
        List<NodoUbicacion> hijosRaiz = raiz.getHijos();
        for (int i = 0; i < hijosRaiz.size(); i++) {
            boolean esUltimo = (i == hijosRaiz.size() - 1);
            construirRepresentacion(hijosRaiz.get(i), "", esUltimo, 1, sb);
        }
        return sb.toString();
    }

    private void construirRepresentacion(
            NodoUbicacion nodo,
            String prefijo,
            boolean esUltimo,
            int nivel,
            StringBuilder sb
    ) {
        sb.append(prefijo)
                .append(esUltimo ? "└── " : "├── ")
                .append(nodo)
                .append(" (Nivel ")
                .append(nivel)
                .append(")\n");

        String prefijoHijo = prefijo + (esUltimo ? "    " : "│   ");
        List<NodoUbicacion> hijos = nodo.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            construirRepresentacion(hijos.get(i), prefijoHijo, i == hijos.size() - 1, nivel + 1, sb);
        }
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
