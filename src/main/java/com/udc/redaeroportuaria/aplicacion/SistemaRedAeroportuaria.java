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

    /**
     * Precarga la red inicial de aeropuertos (34 ubicaciones reales en 5 niveles
     * y 13 aeropuertos con 23 rutas aereas dirigidas) si el sistema esta vacio.
     */
    public void cargarDatosIniciales() {
        if (contarUbicacionesReales() > 0 || contarAeropuertos() > 0) {
            return;
        }
        cargarUbicacionesIniciales();
        cargarConexionesIniciales();
    }

    private void cargarUbicacionesIniciales() {
        String raiz = ArbolGeograficoAeropuertos.CODIGO_RAIZ;

        // Regiones (Nivel 1)
        registrarUbicacionGeografica(raiz, "REG-SAM", "America del Sur", TipoUbicacion.REGION);
        registrarUbicacionGeografica(raiz, "REG-NAM", "America del Norte", TipoUbicacion.REGION);
        registrarUbicacionGeografica(raiz, "REG-EUR", "Europa", TipoUbicacion.REGION);

        // Paises (Nivel 2)
        registrarUbicacionGeografica("REG-SAM", "PA-COL", "Colombia", TipoUbicacion.PAIS);
        registrarUbicacionGeografica("REG-SAM", "PA-PER", "Peru", TipoUbicacion.PAIS);
        registrarUbicacionGeografica("REG-SAM", "PA-BRA", "Brasil", TipoUbicacion.PAIS);
        registrarUbicacionGeografica("REG-NAM", "PA-USA", "Estados Unidos", TipoUbicacion.PAIS);
        registrarUbicacionGeografica("REG-EUR", "PA-ESP", "Espana", TipoUbicacion.PAIS);

        // Ciudades (Nivel 3) y Aeropuertos (Nivel 4)
        registrarCiudadConAeropuerto("PA-COL", "CIU-BOG", "Bogota", "Colombia",
                "BOG", "Aeropuerto Internacional El Dorado", true);
        registrarCiudadConAeropuerto("PA-COL", "CIU-CTG", "Cartagena", "Colombia",
                "CTG", "Aeropuerto Internacional Rafael Nunez", true);
        registrarCiudadConAeropuerto("PA-COL", "CIU-MDE", "Medellin", "Colombia",
                "MDE", "Aeropuerto Internacional Jose Maria Cordova", true);
        registrarCiudadConAeropuerto("PA-COL", "CIU-CLO", "Cali", "Colombia",
                "CLO", "Aeropuerto Internacional Alfonso Bonilla Aragon", true);
        registrarCiudadConAeropuerto("PA-COL", "CIU-BAQ", "Barranquilla", "Colombia",
                "BAQ", "Aeropuerto Internacional Ernesto Cortissoz", true);
        registrarCiudadConAeropuerto("PA-COL", "CIU-LET", "Leticia", "Colombia",
                "LET", "Aeropuerto Alfredo Vasquez Cobo", false);

        registrarCiudadConAeropuerto("PA-PER", "CIU-LIM", "Lima", "Peru",
                "LIM", "Aeropuerto Internacional Jorge Chavez", true);
        registrarCiudadConAeropuerto("PA-BRA", "CIU-GRU", "Sao Paulo", "Brasil",
                "GRU", "Aeropuerto Internacional de Guarulhos", true);

        registrarCiudadConAeropuerto("PA-USA", "CIU-MIA", "Miami", "Estados Unidos",
                "MIA", "Miami International Airport", true);
        registrarCiudadConAeropuerto("PA-USA", "CIU-JFK", "Nueva York", "Estados Unidos",
                "JFK", "John F. Kennedy International Airport", true);
        registrarCiudadConAeropuerto("PA-USA", "CIU-ATL", "Atlanta", "Estados Unidos",
                "ATL", "Hartsfield-Jackson Atlanta International Airport", true);

        registrarCiudadConAeropuerto("PA-ESP", "CIU-MAD", "Madrid", "Espana",
                "MAD", "Aeropuerto Adolfo Suarez Madrid-Barajas", true);
        registrarCiudadConAeropuerto("PA-ESP", "CIU-BCN", "Barcelona", "Espana",
                "BCN", "Aeropuerto Josep Tarradellas Barcelona-El Prat", true);
    }

    private void registrarCiudadConAeropuerto(
            String codigoPais,
            String codigoCiudad,
            String nombreCiudad,
            String nombrePais,
            String codigoIata,
            String nombreAeropuerto,
            boolean internacional
    ) {
        registrarUbicacionGeografica(codigoPais, codigoCiudad, nombreCiudad, TipoUbicacion.CIUDAD);
        registrarAeropuerto(codigoCiudad, new Aeropuerto(
                codigoIata,
                nombreAeropuerto,
                nombreCiudad,
                nombrePais,
                internacional
        ));
    }

    private void cargarConexionesIniciales() {
        registrarConexionAerea("BOG", "CTG", 655);
        registrarConexionAerea("CTG", "BOG", 655);
        registrarConexionAerea("BOG", "MDE", 240);
        registrarConexionAerea("MDE", "BOG", 240);
        registrarConexionAerea("BOG", "CLO", 285);
        registrarConexionAerea("CLO", "BOG", 285);
        registrarConexionAerea("BOG", "BAQ", 700);
        registrarConexionAerea("BAQ", "BOG", 700);
        registrarConexionAerea("BAQ", "CTG", 100);
        registrarConexionAerea("CLO", "MDE", 330);
        registrarConexionAerea("MDE", "CTG", 465);

        registrarConexionAerea("BOG", "LIM", 1890);
        registrarConexionAerea("LIM", "BOG", 1890);
        registrarConexionAerea("BOG", "GRU", 4335);
        registrarConexionAerea("LIM", "GRU", 3465);
        registrarConexionAerea("BOG", "JFK", 4000);

        registrarConexionAerea("CTG", "MIA", 1760);
        registrarConexionAerea("MIA", "CTG", 1760);
        registrarConexionAerea("MIA", "JFK", 1755);
        registrarConexionAerea("JFK", "MIA", 1755);
        registrarConexionAerea("MIA", "ATL", 960);

        registrarConexionAerea("JFK", "MAD", 5765);
        registrarConexionAerea("MAD", "BCN", 505);
    }
}
