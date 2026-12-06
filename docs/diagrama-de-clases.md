# Diagrama de clases

El diagrama refleja las responsabilidades y relaciones que conectan la interfaz
de consola con el modelo y las estructuras de datos.

```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class MenuRedAeroportuaria {
        +iniciar()
    }
    class SistemaRedAeroportuaria {
        +cargarDatosIniciales()
        +registrarAeropuerto()
        +retirarUbicacion()
        +consultarRutaMenosEscalas()
        +consultarRutaMasCorta()
    }
    class ArbolGeograficoAeropuertos {
        +registrarUbicacion()
        +buscarUbicacion()
        +recorridoProfundidad()
        +recorridoPorNiveles()
    }
    class RedConexionesAereas {
        +registrarConexion()
        +recorrerPorAmplitud()
        +recorrerPorProfundidad()
        +calcularRutaMasCorta()
    }
    class NodoUbicacion {
        -String codigo
        -String nombre
        -TipoUbicacion tipo
        -NodoUbicacion padre
        -List~NodoUbicacion~ hijos
    }
    class Aeropuerto {
        -String codigoIata
        -String nombre
        -String ciudad
        -String pais
        -boolean internacional
    }
    class TipoUbicacion {
        <<enumeration>>
        RED_GLOBAL
        REGION
        PAIS
        CIUDAD
        AEROPUERTO
    }
    class ConexionAerea {
        -String codigoOrigen
        -String codigoDestino
        -double distanciaKilometros
    }
    class ResultadoRuta {
        -List~String~ aeropuertos
        -double distanciaTotalKilometros
        -boolean rutaEncontrada
    }

    Main ..> SistemaRedAeroportuaria : crea y precarga
    Main ..> MenuRedAeroportuaria : inicia
    MenuRedAeroportuaria ..> SistemaRedAeroportuaria : coordina acciones
    SistemaRedAeroportuaria *-- ArbolGeograficoAeropuertos
    SistemaRedAeroportuaria *-- RedConexionesAereas
    ArbolGeograficoAeropuertos *-- NodoUbicacion : organiza
    NodoUbicacion --> TipoUbicacion : clasifica
    NodoUbicacion o-- Aeropuerto : solo para tipo aeropuerto
    RedConexionesAereas o-- Aeropuerto : vertices
    RedConexionesAereas *-- ConexionAerea : aristas dirigidas
    RedConexionesAereas ..> ResultadoRuta : devuelve
```
