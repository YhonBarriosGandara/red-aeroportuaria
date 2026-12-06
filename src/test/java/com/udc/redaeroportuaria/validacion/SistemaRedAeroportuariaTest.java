package com.udc.redaeroportuaria.validacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.udc.redaeroportuaria.aplicacion.SistemaRedAeroportuaria;
import com.udc.redaeroportuaria.modelo.Aeropuerto;
import com.udc.redaeroportuaria.modelo.TipoUbicacion;
import java.util.List;
import org.junit.jupiter.api.Test;

class SistemaRedAeroportuariaTest {

    @Test
    void precargaDatosUnaSolaVezYCalculaRutasEsperadas() {
        SistemaRedAeroportuaria sistema = new SistemaRedAeroportuaria();
        sistema.cargarDatosIniciales();
        sistema.cargarDatosIniciales();

        assertEquals(34, sistema.contarUbicacionesReales());
        assertEquals(13, sistema.contarAeropuertos());
        assertEquals(23, sistema.contarConexionesAereas());
        assertEquals(4, sistema.calcularAltura());

        var menosEscalas = sistema.consultarRutaMenosEscalas("BAQ", "JFK");
        var masCorta = sistema.consultarRutaMasCorta("BAQ", "JFK");
        assertEquals(List.of("BAQ", "BOG", "JFK"), menosEscalas.getAeropuertos());
        assertEquals(List.of("BAQ", "CTG", "MIA", "JFK"), masCorta.getAeropuertos());
        assertEquals(3615, masCorta.getDistanciaTotalKilometros());
    }

    @Test
    void aeropuertoAisladoNoTieneRutasNiGrados() {
        SistemaRedAeroportuaria sistema = new SistemaRedAeroportuaria();
        sistema.cargarDatosIniciales();

        assertEquals(0, sistema.calcularGradoEntrada("LET"));
        assertEquals(0, sistema.calcularGradoSalida("LET"));
        assertEquals(List.of("LET"), sistema.recorrerAmplitud("LET"));
        assertFalse(sistema.consultarRutaMenosEscalas("BOG", "LET").isRutaEncontrada());
        assertFalse(sistema.consultarRutaMasCorta("BOG", "LET").isRutaEncontrada());
    }

    @Test
    void retirarAeropuertoSincronizaArbolYGrafoYLimpiaRutas() {
        SistemaRedAeroportuaria sistema = new SistemaRedAeroportuaria();
        sistema.cargarDatosIniciales();
        Aeropuerto nuevo = new Aeropuerto("XYZ", "Aeropuerto de prueba", "Cartagena", "Colombia", false);

        assertTrue(sistema.registrarAeropuerto("CIU-CTG", nuevo));
        assertTrue(sistema.registrarConexionAerea("CTG", "XYZ", 50));
        assertTrue(sistema.registrarConexionAerea("XYZ", "MIA", 1750));
        assertTrue(sistema.retirarUbicacion("XYZ"));

        assertNull(sistema.consultarUbicacion("XYZ"));
        assertNull(sistema.consultarAeropuerto("XYZ"));
        assertFalse(sistema.existeConexionDirecta("CTG", "XYZ"));
        assertFalse(sistema.existeConexionDirecta("XYZ", "MIA"));
        assertEquals(2, sistema.calcularGradoSalida("CTG"));
        assertEquals(2, sistema.calcularGradoEntrada("MIA"));
    }

    @Test
    void rechazaJerarquiaGeograficaInvalida() {
        SistemaRedAeroportuaria sistema = new SistemaRedAeroportuaria();
        assertTrue(sistema.registrarUbicacionGeografica(
                "RED-GLOBAL", "REG-SAM", "America del Sur", TipoUbicacion.REGION
        ));
        assertThrows(
                IllegalArgumentException.class,
                () -> sistema.registrarUbicacionGeografica(
                        "RED-GLOBAL", "PA-COL", "Colombia", TipoUbicacion.PAIS
                )
        );
    }
}
