package com.udc.redaeroportuaria.validacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.udc.redaeroportuaria.geografico.ArbolGeograficoAeropuertos;
import com.udc.redaeroportuaria.modelo.Aeropuerto;
import com.udc.redaeroportuaria.modelo.NodoUbicacion;
import com.udc.redaeroportuaria.modelo.TipoUbicacion;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArbolGeograficoAeropuertosTest {

    @Test
    void registraJerarquiaYCalculaNivelAlturaYRecorridos() {
        ArbolGeograficoAeropuertos arbol = new ArbolGeograficoAeropuertos();
        NodoUbicacion region = new NodoUbicacion("REG-SAM", "America del Sur", TipoUbicacion.REGION);
        NodoUbicacion pais = new NodoUbicacion("PA-COL", "Colombia", TipoUbicacion.PAIS);
        NodoUbicacion ciudad = new NodoUbicacion("CIU-BOG", "Bogota", TipoUbicacion.CIUDAD);
        NodoUbicacion aeropuerto = new NodoUbicacion(
                new Aeropuerto("BOG", "El Dorado", "Bogota", "Colombia", true)
        );

        assertTrue(arbol.registrarUbicacion(ArbolGeograficoAeropuertos.CODIGO_RAIZ, region));
        assertTrue(arbol.registrarUbicacion("REG-SAM", pais));
        assertTrue(arbol.registrarUbicacion("PA-COL", ciudad));
        assertTrue(arbol.registrarUbicacion("CIU-BOG", aeropuerto));

        assertEquals(4, arbol.calcularNivel("BOG"));
        assertEquals(4, arbol.calcularAltura());
        assertEquals(List.of("RED-GLOBAL", "REG-SAM", "PA-COL", "CIU-BOG", "BOG"),
                arbol.recorridoPorNiveles().stream().map(NodoUbicacion::getCodigo).toList());
        assertEquals("CIU-BOG", arbol.consultarPadre("BOG").getCodigo());
        assertEquals(List.of(aeropuerto), arbol.consultarHijos("CIU-BOG"));
    }

    @Test
    void impideRetirarRaizONodosConHijosYPermiteRetirarUnaHoja() {
        ArbolGeograficoAeropuertos arbol = new ArbolGeograficoAeropuertos();
        NodoUbicacion region = new NodoUbicacion("REG-SAM", "America del Sur", TipoUbicacion.REGION);
        NodoUbicacion pais = new NodoUbicacion("PA-COL", "Colombia", TipoUbicacion.PAIS);
        NodoUbicacion ciudad = new NodoUbicacion("CIU-BOG", "Bogota", TipoUbicacion.CIUDAD);

        arbol.registrarUbicacion(ArbolGeograficoAeropuertos.CODIGO_RAIZ, region);
        arbol.registrarUbicacion("REG-SAM", pais);
        arbol.registrarUbicacion("PA-COL", ciudad);

        assertFalse(arbol.eliminarUbicacion(ArbolGeograficoAeropuertos.CODIGO_RAIZ));
        assertFalse(arbol.eliminarUbicacion("REG-SAM"));
        assertFalse(arbol.eliminarUbicacion("PA-COL"));
        assertTrue(arbol.eliminarUbicacion("CIU-BOG"));
        assertNull(arbol.buscarUbicacion("CIU-BOG"));
        assertEquals(0, arbol.consultarHijos("PA-COL").size());
    }
}
