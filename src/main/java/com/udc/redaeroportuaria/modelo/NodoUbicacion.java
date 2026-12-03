package com.udc.redaeroportuaria.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa un nodo dentro de la jerarquia geografica aeroportuaria.
 */
public class NodoUbicacion {

    private final String codigo;
    private String nombre;
    private final TipoUbicacion tipo;
    private NodoUbicacion padre;
    private final List<NodoUbicacion> hijos;
    private final Aeropuerto aeropuerto;

    public NodoUbicacion(String codigo, String nombre, TipoUbicacion tipo) {
        this(codigo, nombre, tipo, null);
    }

    public NodoUbicacion(Aeropuerto aeropuerto) {
        this(
                Objects.requireNonNull(aeropuerto, "El aeropuerto no puede ser nulo.").getCodigoIata(),
                aeropuerto.getNombre(),
                TipoUbicacion.AEROPUERTO,
                aeropuerto
        );
    }

    private NodoUbicacion(String codigo, String nombre, TipoUbicacion tipo, Aeropuerto aeropuerto) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de ubicacion no puede ser nulo.");
        }
        if (tipo == TipoUbicacion.AEROPUERTO && aeropuerto == null) {
            throw new IllegalArgumentException("Un nodo de tipo AEROPUERTO requiere una entidad Aeropuerto asociada.");
        }
        if (tipo != TipoUbicacion.AEROPUERTO && aeropuerto != null) {
            throw new IllegalArgumentException("Solo los nodos de tipo AEROPUERTO pueden asociar un Aeropuerto.");
        }

        this.codigo = normalizarTextoRequerido(codigo, "codigo de la ubicacion").toUpperCase();
        this.nombre = normalizarTextoRequerido(nombre, "nombre de la ubicacion");
        this.tipo = tipo;
        this.aeropuerto = aeropuerto;
        this.hijos = new ArrayList<>();
    }

    private static String normalizarTextoRequerido(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede ser nulo ni vacio.");
        }
        return valor.trim();
    }

    public void agregarHijo(NodoUbicacion hijo) {
        Objects.requireNonNull(hijo, "El nodo hijo no puede ser nulo.");
        if (!hijos.contains(hijo)) {
            hijo.padre = this;
            hijos.add(hijo);
        }
    }

    public boolean removerHijo(NodoUbicacion hijo) {
        if (hijo != null && hijos.remove(hijo)) {
            hijo.padre = null;
            return true;
        }
        return false;
    }

    public boolean esHoja() {
        return hijos.isEmpty();
    }

    public boolean tieneHijos() {
        return !hijos.isEmpty();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nuevoNombre) {
        String nombreNormalizado = normalizarTextoRequerido(nuevoNombre, "nuevo nombre de la ubicacion");
        this.nombre = nombreNormalizado;
        if (this.aeropuerto != null) {
            this.aeropuerto.setNombre(nombreNormalizado);
        }
    }

    public TipoUbicacion getTipo() {
        return tipo;
    }

    public NodoUbicacion getPadre() {
        return padre;
    }

    public List<NodoUbicacion> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    public Aeropuerto getAeropuerto() {
        return aeropuerto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NodoUbicacion otro)) {
            return false;
        }
        return codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return "[" + tipo.getEtiqueta() + "] " + codigo + " - " + nombre;
    }
}
