package com.udc.redaeroportuaria.aplicacion;

import com.udc.redaeroportuaria.conexiones.ConexionAerea;
import com.udc.redaeroportuaria.conexiones.RedConexionesAereas;
import com.udc.redaeroportuaria.conexiones.ResultadoRuta;
import com.udc.redaeroportuaria.geografico.ArbolGeograficoAeropuertos;
import com.udc.redaeroportuaria.modelo.Aeropuerto;
import com.udc.redaeroportuaria.modelo.NodoUbicacion;
import com.udc.redaeroportuaria.modelo.TipoUbicacion;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Servicio central de la aplicacion que coordina e integra el arbol geografico
 * con el grafo dirigido ponderado de conexiones aereas.
 */
public class SistemaRedAeroportuaria {

    private final ArbolGeograficoAeropuertos ubicaciones;
    private final RedConexionesAereas conexiones;

    public SistemaRedAeroportuaria() {
        this.ubicaciones = new ArbolGeograficoAeropuertos();
        this.conexiones = new RedConexionesAereas();
    }

    /**
     * Registra una ubicacion geografica intermedia (Region, Pais o Ciudad) dentro del arbol.
     */
    public boolean registrarUbicacionGeografica(
            String codigoPadre,
            String codigo,
            String nombre,
            TipoUbicacion tipo
    ) {
        if (tipo == null || tipo == TipoUbicacion.RED_GLOBAL || tipo == TipoUbicacion.AEROPUERTO) {
            throw new IllegalArgumentException(
                    "Solo se permiten ubicaciones geograficas de tipo REGION, PAIS o CIUDAD."
            );
        }
        NodoUbicacion nueva = new NodoUbicacion(codigo, nombre, tipo);
        return ubicaciones.registrarUbicacion(codigoPadre, nueva);
    }

    /**
     * Registra de forma sincronizada un nuevo aeropuerto debajo de una ciudad en el arbol
     * y lo incorpora como vertice dentro del grafo de conexiones aereas.
     */
    public boolean registrarAeropuerto(String codigoCiudad, Aeropuerto aeropuerto) {
        Objects.requireNonNull(aeropuerto, "El aeropuerto no puede ser nulo.");
        NodoUbicacion ciudad = ubicaciones.buscarUbicacion(codigoCiudad);
        if (ciudad == null || ciudad.getTipo() != TipoUbicacion.CIUDAD) {
            return false;
        }
        String codigoIata = aeropuerto.getCodigoIata();
        if (ubicaciones.buscarUbicacion(codigoIata) != null || conexiones.existeAeropuerto(codigoIata)) {
            return false;
        }

        NodoUbicacion nodoAeropuerto = new NodoUbicacion(aeropuerto);
        boolean insertadoEnArbol = ubicaciones.registrarUbicacion(ciudad, nodoAeropuerto);
        if (!insertadoEnArbol) {
            return false;
        }

        boolean registradoEnGrafo = conexiones.registrarAeropuerto(aeropuerto);
        if (!registradoEnGrafo) {
            ubicaciones.eliminarUbicacion(codigoIata);
            return false;
        }
        return true;
    }

    /**
     * Retira una ubicacion o aeropuerto del sistema respetando la politica de proteccion jerarquica.
     * Cuando se retira un aeropuerto, tambien se eliminan su vertice y todas sus rutas entrantes y salientes.
     */
    public boolean retirarUbicacion(String codigo) {
        NodoUbicacion nodo = ubicaciones.buscarUbicacion(codigo);
        if (nodo == null || nodo.getTipo() == TipoUbicacion.RED_GLOBAL || nodo.tieneHijos()) {
            return false;
        }

        boolean eliminadoDeArbol = ubicaciones.eliminarUbicacion(nodo.getCodigo());
        if (eliminadoDeArbol && nodo.getTipo() == TipoUbicacion.AEROPUERTO) {
            conexiones.retirarAeropuerto(nodo.getCodigo());
        }
        return eliminadoDeArbol;
    }

    public boolean modificarUbicacion(String codigo, String nuevoNombre) {
        return ubicaciones.modificarUbicacion(codigo, nuevoNombre);
    }

    public NodoUbicacion consultarUbicacion(String codigo) {
        return ubicaciones.buscarUbicacion(codigo);
    }

    public NodoUbicacion consultarUbicacionAeropuerto(String codigoIata) {
        NodoUbicacion nodo = ubicaciones.buscarUbicacion(codigoIata);
        if (nodo != null && nodo.getTipo() == TipoUbicacion.AEROPUERTO) {
            return nodo;
        }
        return null;
    }

    public List<NodoUbicacion> consultarHijos(String codigo) {
        return ubicaciones.consultarHijos(codigo);
    }

    public NodoUbicacion consultarPadre(String codigo) {
        return ubicaciones.consultarPadre(codigo);
    }

    public int calcularNivel(String codigo) {
        return ubicaciones.calcularNivel(codigo);
    }

    public int calcularAltura() {
        return ubicaciones.calcularAltura();
    }

    public int calcularAlturaSubarbol(String codigo) {
        return ubicaciones.calcularAlturaSubarbol(codigo);
    }

    public List<NodoUbicacion> recorrerOrganizacionProfundidad() {
        return ubicaciones.recorridoProfundidad();
    }

    public List<NodoUbicacion> recorrerOrganizacionPorNiveles() {
        return ubicaciones.recorridoPorNiveles();
    }

    public String representarJerarquia() {
        return ubicaciones.representarJerarquia();
    }

    public int contarUbicacionesReales() {
        return ubicaciones.contarUbicacionesReales();
    }

    public boolean registrarConexionAerea(String origen, String destino, double distanciaKilometros) {
        return conexiones.registrarConexion(origen, destino, distanciaKilometros);
    }

    public boolean eliminarConexionAerea(String origen, String destino) {
        return conexiones.eliminarConexion(origen, destino);
    }

    public List<ConexionAerea> consultarRutasAereas(String codigoIata) {
        return conexiones.consultarConexiones(codigoIata);
    }

    public boolean existeConexionDirecta(String origen, String destino) {
        return conexiones.existeConexionDirecta(origen, destino);
    }

    public int calcularGradoSalida(String codigoIata) {
        return conexiones.calcularGradoSalida(codigoIata);
    }

    public int calcularGradoEntrada(String codigoIata) {
        return conexiones.calcularGradoEntrada(codigoIata);
    }

    public List<String> recorrerAmplitud(String origen) {
        return conexiones.recorrerPorAmplitud(origen);
    }

    public Map<Integer, List<String>> recorrerAmplitudPorNiveles(String origen) {
        return conexiones.recorrerPorAmplitudPorNiveles(origen);
    }

    public List<String> recorrerProfundidadRed(String origen) {
        return conexiones.recorrerPorProfundidad(origen);
    }

    public ResultadoRuta consultarRutaMenosEscalas(String origen, String destino) {
        return conexiones.consultarRutaMenosEscalas(origen, destino);
    }

    public ResultadoRuta consultarRutaMasCorta(String origen, String destino) {
        return conexiones.calcularRutaMasCorta(origen, destino);
    }

    public Aeropuerto consultarAeropuerto(String codigoIata) {
        return conexiones.consultarAeropuerto(codigoIata);
    }

    public Map<String, Aeropuerto> obtenerAeropuertos() {
        return conexiones.obtenerAeropuertos();
    }

    public int contarAeropuertos() {
        return conexiones.contarAeropuertos();
    }

    public int contarConexionesAereas() {
        return conexiones.contarConexiones();
    }

    public ArbolGeograficoAeropuertos getUbicaciones() {
        return ubicaciones;
    }

    public RedConexionesAereas getConexiones() {
        return conexiones;
    }
}
