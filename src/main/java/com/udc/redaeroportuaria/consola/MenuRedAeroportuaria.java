package com.udc.redaeroportuaria.consola;

import com.udc.redaeroportuaria.aplicacion.SistemaRedAeroportuaria;
import com.udc.redaeroportuaria.conexiones.ConexionAerea;
import com.udc.redaeroportuaria.conexiones.ResultadoRuta;
import com.udc.redaeroportuaria.modelo.Aeropuerto;
import com.udc.redaeroportuaria.modelo.NodoUbicacion;
import com.udc.redaeroportuaria.modelo.TipoUbicacion;
import java.util.List;
import java.util.Scanner;

/**
 * Interfaz interactiva de consola para administrar la red aeroportuaria.
 */
public class MenuRedAeroportuaria {

    private final SistemaRedAeroportuaria sistema;
    private final Scanner entrada;

    public MenuRedAeroportuaria(SistemaRedAeroportuaria sistema) {
        this.sistema = sistema;
        this.entrada = new Scanner(System.in);
    }

    public void iniciar() {
        System.out.println("====================================================");
        System.out.println("RED AEROPORTUARIA");
        System.out.println("Administracion geografica y conexiones aereas");
        System.out.println("====================================================");

        while (true) {
            mostrarMenu();
            Integer opcion = leerEntero("Selecciona una opcion: ");
            if (opcion == null || opcion == 0) {
                System.out.println("Hasta pronto.");
                return;
            }
            ejecutarOpcion(opcion);
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("--------------- MENU PRINCIPAL ----------------");
        System.out.println(" 1. Ver resumen de la red");
        System.out.println(" 2. Visualizar jerarquia geografica");
        System.out.println(" 3. Buscar ubicacion por codigo");
        System.out.println(" 4. Consultar hijos de una ubicacion");
        System.out.println(" 5. Consultar padre de una ubicacion");
        System.out.println(" 6. Consultar nivel y altura");
        System.out.println(" 7. Recorrer jerarquia en profundidad (DFS)");
        System.out.println(" 8. Recorrer jerarquia por niveles (BFS)");
        System.out.println(" 9. Registrar region, pais o ciudad");
        System.out.println("10. Registrar aeropuerto en una ciudad");
        System.out.println("11. Modificar nombre de una ubicacion");
        System.out.println("12. Retirar ubicacion u aeropuerto");
        System.out.println("13. Consultar o administrar conexiones");
        System.out.println("14. Explorar la red aerea (BFS y DFS)");
        System.out.println("15. Comparar rutas: menos escalas y menor distancia");
        System.out.println(" 0. Salir");
        System.out.println("------------------------------------------------");
    }

    private void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> mostrarResumen();
            case 2 -> System.out.print(sistema.representarJerarquia());
            case 3 -> buscarUbicacion();
            case 4 -> consultarHijos();
            case 5 -> consultarPadre();
            case 6 -> consultarNivelYAltura();
            case 7 -> mostrarRecorridoGeografico(sistema.recorrerOrganizacionProfundidad());
            case 8 -> mostrarRecorridoGeografico(sistema.recorrerOrganizacionPorNiveles());
            case 9 -> registrarUbicacionGeografica();
            case 10 -> registrarAeropuerto();
            case 11 -> modificarUbicacion();
            case 12 -> retirarUbicacion();
            case 13 -> administrarConexiones();
            case 14 -> explorarRedAerea();
            case 15 -> consultarRutas();
            default -> System.out.println("Opcion invalida. Selecciona un numero entre 0 y 15.");
        }
    }

    private void mostrarResumen() {
        System.out.println("Ubicaciones geograficas: " + sistema.contarUbicacionesReales());
        System.out.println("Aeropuertos: " + sistema.contarAeropuertos());
        System.out.println("Conexiones dirigidas: " + sistema.contarConexionesAereas());
        System.out.println("Altura de la jerarquia: " + sistema.calcularAltura());
    }

    private void buscarUbicacion() {
        String codigo = leerTexto("Codigo de ubicacion o IATA: ");
        if (codigo == null) {
            return;
        }
        NodoUbicacion ubicacion = sistema.consultarUbicacion(codigo);
        if (ubicacion == null) {
            System.out.println("No existe una ubicacion con ese codigo.");
            return;
        }
        System.out.println(ubicacion);
        if (ubicacion.getAeropuerto() != null) {
            System.out.println(ubicacion.getAeropuerto());
        }
    }

    private void consultarHijos() {
        String codigo = leerTexto("Codigo de la ubicacion: ");
        if (codigo == null) {
            return;
        }
        if (sistema.consultarUbicacion(codigo) == null) {
            System.out.println("No existe una ubicacion con ese codigo.");
            return;
        }
        List<NodoUbicacion> hijos = sistema.consultarHijos(codigo);
        if (hijos.isEmpty()) {
            System.out.println("La ubicacion no tiene hijos.");
            return;
        }
        hijos.forEach(System.out::println);
    }

    private void consultarPadre() {
        String codigo = leerTexto("Codigo de la ubicacion: ");
        if (codigo == null) {
            return;
        }
        NodoUbicacion ubicacion = sistema.consultarUbicacion(codigo);
        if (ubicacion == null) {
            System.out.println("No existe una ubicacion con ese codigo.");
            return;
        }
        NodoUbicacion padre = sistema.consultarPadre(codigo);
        System.out.println(padre == null ? "La ubicacion es la raiz global." : padre.toString());
    }

    private void consultarNivelYAltura() {
        String codigo = leerTexto("Codigo de la ubicacion: ");
        if (codigo == null) {
            return;
        }
        int nivel = sistema.calcularNivel(codigo);
        if (nivel < 0) {
            System.out.println("No existe una ubicacion con ese codigo.");
            return;
        }
        System.out.println("Nivel: " + nivel);
        System.out.println("Altura del subarbol: " + sistema.calcularAlturaSubarbol(codigo));
    }

    private void mostrarRecorridoGeografico(List<NodoUbicacion> recorrido) {
        recorrido.forEach(System.out::println);
    }

    private void registrarUbicacionGeografica() {
        System.out.println("Tipo: 1. Region | 2. Pais | 3. Ciudad");
        Integer opcionTipo = leerEntero("Selecciona el tipo: ");
        if (opcionTipo == null) {
            return;
        }
        TipoUbicacion tipo = switch (opcionTipo) {
            case 1 -> TipoUbicacion.REGION;
            case 2 -> TipoUbicacion.PAIS;
            case 3 -> TipoUbicacion.CIUDAD;
            default -> null;
        };
        if (tipo == null) {
            System.out.println("Tipo invalido.");
            return;
        }

        String codigoPadre = leerTexto("Codigo del padre: ");
        String codigo = leerTexto("Codigo de la nueva ubicacion: ");
        String nombre = leerTexto("Nombre: ");
        if (codigoPadre == null || codigo == null || nombre == null) {
            return;
        }
        try {
            boolean registrada = sistema.registrarUbicacionGeografica(codigoPadre, codigo, nombre, tipo);
            System.out.println(registrada ? "Ubicacion registrada." : "No se registro: padre inexistente o codigo duplicado.");
        } catch (IllegalArgumentException ex) {
            System.out.println("No se pudo registrar: " + ex.getMessage());
        }
    }

    private void registrarAeropuerto() {
        String ciudadCodigo = leerTexto("Codigo de la ciudad: ");
        String codigoIata = leerTexto("Codigo IATA: ");
        String nombre = leerTexto("Nombre del aeropuerto: ");
        String ciudad = leerTexto("Nombre de la ciudad: ");
        String pais = leerTexto("Nombre del pais: ");
        if (ciudadCodigo == null || codigoIata == null || nombre == null || ciudad == null || pais == null) {
            return;
        }
        Boolean internacional = leerSiNo("Es internacional? (s/n): ");
        if (internacional == null) {
            return;
        }
        Aeropuerto aeropuerto = new Aeropuerto(codigoIata, nombre, ciudad, pais, internacional);
        boolean registrado = sistema.registrarAeropuerto(ciudadCodigo, aeropuerto);
        System.out.println(registrado ? "Aeropuerto registrado en el arbol y el grafo."
                : "No se registro: la ciudad no existe o el codigo IATA ya esta ocupado.");
    }

    private void modificarUbicacion() {
        String codigo = leerTexto("Codigo de la ubicacion: ");
        String nombre = leerTexto("Nuevo nombre: ");
        if (codigo == null || nombre == null) {
            return;
        }
        System.out.println(sistema.modificarUbicacion(codigo, nombre)
                ? "Nombre actualizado."
                : "No se modifico: codigo inexistente o corresponde a la raiz global.");
    }

    private void retirarUbicacion() {
        String codigo = leerTexto("Codigo de la ubicacion u aeropuerto: ");
        if (codigo == null) {
            return;
        }
        System.out.println(sistema.retirarUbicacion(codigo)
                ? "Ubicacion retirada. Si era un aeropuerto, tambien se limpiaron sus rutas."
                : "No se retiro: no existe, es la raiz o todavia tiene hijos.");
    }

    private void administrarConexiones() {
        System.out.println("1. Consultar rutas salientes y grados");
        System.out.println("2. Registrar conexion dirigida");
        System.out.println("3. Eliminar conexion dirigida");
        System.out.println("4. Verificar conexion directa");
        System.out.println("0. Volver");
        Integer opcion = leerEntero("Selecciona una opcion: ");
        if (opcion == null || opcion == 0) {
            return;
        }
        switch (opcion) {
            case 1 -> consultarConexiones();
            case 2 -> registrarConexion();
            case 3 -> eliminarConexion();
            case 4 -> consultarConexionDirecta();
            default -> System.out.println("Opcion invalida.");
        }
    }

    private void consultarConexiones() {
        String codigo = leerTexto("Codigo IATA: ");
        if (codigo == null) {
            return;
        }
        Aeropuerto aeropuerto = sistema.consultarAeropuerto(codigo);
        if (aeropuerto == null) {
            System.out.println("Aeropuerto no registrado.");
            return;
        }
        System.out.println(aeropuerto);
        List<ConexionAerea> rutas = sistema.consultarRutasAereas(codigo);
        if (rutas.isEmpty()) {
            System.out.println("Sin rutas salientes.");
        } else {
            rutas.forEach(System.out::println);
        }
        System.out.println("Grado de salida: " + sistema.calcularGradoSalida(codigo));
        System.out.println("Grado de entrada: " + sistema.calcularGradoEntrada(codigo));
    }

    private void registrarConexion() {
        String origen = leerTexto("Aeropuerto de origen: ");
        String destino = leerTexto("Aeropuerto de destino: ");
        if (origen == null || destino == null) {
            return;
        }
        Double distancia = leerDistancia();
        if (distancia == null) {
            return;
        }
        System.out.println(sistema.registrarConexionAerea(origen, destino, distancia)
                ? "Conexion dirigida registrada."
                : "No se registro: verifica que ambos aeropuertos existan y que la ruta no este duplicada.");
    }

    private void eliminarConexion() {
        String origen = leerTexto("Aeropuerto de origen: ");
        String destino = leerTexto("Aeropuerto de destino: ");
        if (origen == null || destino == null) {
            return;
        }
        System.out.println(sistema.eliminarConexionAerea(origen, destino)
                ? "Conexion eliminada."
                : "No existe esa conexion dirigida.");
    }

    private void consultarConexionDirecta() {
        String origen = leerTexto("Aeropuerto de origen: ");
        String destino = leerTexto("Aeropuerto de destino: ");
        if (origen == null || destino == null) {
            return;
        }
        Aeropuerto aeropuertoOrigen = sistema.consultarAeropuerto(origen);
        Aeropuerto aeropuertoDestino = sistema.consultarAeropuerto(destino);
        if (aeropuertoOrigen == null || aeropuertoDestino == null) {
            System.out.println("Uno o ambos aeropuertos no estan registrados.");
            return;
        }
        String ruta = aeropuertoOrigen.getCodigoIata() + " -> " + aeropuertoDestino.getCodigoIata();
        System.out.println(sistema.existeConexionDirecta(origen, destino)
                ? "Existe conexion directa: " + ruta
                : "No existe conexion directa: " + ruta);
    }

    private void explorarRedAerea() {
        String origen = leerTexto("Aeropuerto de origen: ");
        if (origen == null) {
            return;
        }
        List<String> amplitud = sistema.recorrerAmplitud(origen);
        if (amplitud.isEmpty()) {
            System.out.println("Aeropuerto de origen no registrado.");
            return;
        }
        System.out.println("BFS por niveles: " + sistema.recorrerAmplitudPorNiveles(origen));
        System.out.println("DFS: " + sistema.recorrerProfundidadRed(origen));
    }

    private void consultarRutas() {
        String origen = leerTexto("Aeropuerto de origen: ");
        String destino = leerTexto("Aeropuerto de destino: ");
        if (origen == null || destino == null) {
            return;
        }
        ResultadoRuta menosEscalas = sistema.consultarRutaMenosEscalas(origen, destino);
        ResultadoRuta masCorta = sistema.consultarRutaMasCorta(origen, destino);
        System.out.println("Menos escalas: " + menosEscalas.formatearRuta());
        System.out.println("Menor distancia: " + masCorta.formatearRuta());
    }

    private Integer leerEntero(String mensaje) {
        while (true) {
            String valor = leerTexto(mensaje);
            if (valor == null) {
                return null;
            }
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException ex) {
                System.out.println("Entrada invalida. Escribe un numero entero.");
            }
        }
    }

    private Double leerDistancia() {
        while (true) {
            String valor = leerTexto("Distancia en kilometros (mayor que cero): ");
            if (valor == null) {
                return null;
            }
            try {
                double distancia = Double.parseDouble(valor);
                if (Double.isFinite(distancia) && distancia > 0) {
                    return distancia;
                }
            } catch (NumberFormatException ex) {
                System.out.println("Entrada invalida. Escribe una distancia numerica finita.");
                continue;
            }
            System.out.println("La distancia debe ser mayor que cero y finita.");
        }
    }

    private Boolean leerSiNo(String mensaje) {
        while (true) {
            String valor = leerTexto(mensaje);
            if (valor == null) {
                return null;
            }
            if (valor.equalsIgnoreCase("s") || valor.equalsIgnoreCase("si")) {
                return true;
            }
            if (valor.equalsIgnoreCase("n") || valor.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Responde s o n.");
        }
    }

    private String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!entrada.hasNextLine()) {
                return null;
            }
            String valor = entrada.nextLine().trim();
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.println("El valor no puede quedar vacio.");
        }
    }
}
