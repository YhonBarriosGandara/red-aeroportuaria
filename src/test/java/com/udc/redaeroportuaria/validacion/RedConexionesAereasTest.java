package com.udc.redaeroportuaria.validacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.udc.redaeroportuaria.conexiones.RedConexionesAereas;
import com.udc.redaeroportuaria.modelo.Aeropuerto;
import java.util.List;
import org.junit.jupiter.api.Test;

class RedConexionesAereasTest {

    @Test
    void bfsYDFSVisitanLaRedEnOrdenesDiferentes() {
        RedConexionesAereas red = nuevaRed("A", "B", "C", "D", "E");
        red.registrarConexion("A", "B", 1);
        red.registrarConexion("A", "C", 1);
        red.registrarConexion("B", "D", 1);
        red.registrarConexion("D", "E", 1);
        red.registrarConexion("C", "E", 1);

        assertEquals(List.of("A", "B", "C", "D", "E"), red.recorrerPorAmplitud("A"));
        assertEquals(List.of("A", "B", "D", "E", "C"), red.recorrerPorProfundidad("A"));
    }

    @Test
    void alRetirarAeropuertoLimpiaRutasEntrantesYSalientes() {
        RedConexionesAereas red = nuevaRed("ORI", "DEST", "OTRO");
        red.registrarConexion("ORI", "DEST", 100);
        red.registrarConexion("DEST", "OTRO", 200);
        red.registrarConexion("OTRO", "DEST", 300);

        assertTrue(red.retirarAeropuerto("DEST"));

        assertEquals(2, red.contarAeropuertos());
        assertEquals(0, red.contarConexiones());
        assertTrue(red.consultarConexiones("ORI").isEmpty());
        assertTrue(red.consultarConexiones("OTRO").isEmpty());
        assertFalse(red.existeAeropuerto("DEST"));
        assertEquals(-1, red.calcularGradoEntrada("DEST"));
    }

    @Test
    void diferenciaMenosEscalasDeMenorDistancia() {
        RedConexionesAereas red = nuevaRed("A", "B", "C", "D");
        red.registrarConexion("A", "D", 30);
        red.registrarConexion("A", "B", 2);
        red.registrarConexion("B", "D", 2);
        red.registrarConexion("A", "C", 10);
        red.registrarConexion("C", "D", 10);

        var menosEscalas = red.consultarRutaMenosEscalas("A", "D");
        var masCorta = red.calcularRutaMasCorta("A", "D");

        assertEquals(List.of("A", "D"), menosEscalas.getAeropuertos());
        assertEquals(30.0, menosEscalas.getDistanciaTotalKilometros(), 0.0);
        assertEquals(List.of("A", "B", "D"), masCorta.getAeropuertos());
        assertEquals(4.0, masCorta.getDistanciaTotalKilometros(), 0.0);
    }

    @Test
    void verificaLaConexionDirectaRespetandoLaDireccion() {
        RedConexionesAereas red = nuevaRed("A", "B");
        red.registrarConexion("A", "B", 100);

        assertTrue(red.existeConexionDirecta("A", "B"));
        assertFalse(red.existeConexionDirecta("B", "A"));
        assertFalse(red.existeConexionDirecta("A", "NO-REGISTRADO"));
    }

    private RedConexionesAereas nuevaRed(String... codigos) {
        RedConexionesAereas red = new RedConexionesAereas();
        for (String codigo : codigos) {
            red.registrarAeropuerto(new Aeropuerto(
                    codigo,
                    "Aeropuerto " + codigo,
                    "Ciudad",
                    "Pais",
                    true
            ));
        }
        return red;
    }
}
