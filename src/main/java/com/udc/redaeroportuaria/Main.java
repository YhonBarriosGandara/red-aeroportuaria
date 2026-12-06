package com.udc.redaeroportuaria;

import com.udc.redaeroportuaria.aplicacion.SistemaRedAeroportuaria;
import com.udc.redaeroportuaria.consola.MenuRedAeroportuaria;

/**
 * Punto de entrada de la aplicacion de consola Red Aeroportuaria.
 */
public class Main {

    public static void main(String[] args) {
        SistemaRedAeroportuaria sistema = new SistemaRedAeroportuaria();
        sistema.cargarDatosIniciales();
        new MenuRedAeroportuaria(sistema).iniciar();
    }
}
