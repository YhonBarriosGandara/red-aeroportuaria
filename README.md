# Red Aeroportuaria

Aplicacion de consola en Java para organizar ubicaciones aeroportuarias en un
arbol geografico y consultar conexiones aereas en un grafo dirigido ponderado.
Caso 4: Red de Aeropuertos.

## Requisitos

- JDK 17 o superior
- Apache Maven

## Ejecutar y probar

```bash
mvn clean test
mvn exec:java
```

Al iniciar, la aplicacion carga una red de ejemplo y presenta un menu interactivo.
El menu permite consultar la jerarquia, administrar ubicaciones y aeropuertos,
gestionar conexiones y verificar si existe una ruta directa, ejecutar recorridos
BFS/DFS y comparar rutas por menor numero de tramos o por distancia.

Las entradas se leen por linea y se validan antes de ejecutar cada operacion.
Las modificaciones realizadas desde la consola son en memoria y se pierden al
cerrar el proceso.

## Datos de ejemplo

La precarga incluye 34 ubicaciones reales en cuatro niveles bajo la raiz,
13 aeropuertos y 23 conexiones dirigidas. `LET` esta aislado intencionalmente
para demostrar consultas sin ruta.

Para `BAQ` a `JFK`, BFS encuentra `BAQ -> BOG -> JFK` (2 tramos, 4.700 km);
Dijkstra encuentra `BAQ -> CTG -> MIA -> JFK` (3 tramos, 3.615 km).

## Estructura

- `modelo`: aeropuertos, nodos y tipos de ubicacion.
- `geografico`: arbol general, jerarquia y recorridos.
- `conexiones`: lista de adyacencia, aristas, BFS/DFS y Dijkstra.
- `aplicacion`: servicio que sincroniza el arbol y el grafo y carga la precarga.
- `consola`: menu interactivo y validacion de entradas.
- `Main`: punto de entrada de la aplicacion.
- `src/test`: pruebas JUnit 5 de estructuras y del sistema integrado.

## Diagramas

- [Arbol geografico](docs/arbol-geografico.md)
- [Grafo dirigido y ponderado](docs/conexiones-aereas.md)
- [Relaciones entre clases](docs/diagrama-de-clases.md)
- [Indice de evidencias tecnicas](docs/README.md)

## Validacion automatizada

La suite cubre la jerarquia y sus eliminaciones protegidas, limpieza de aristas
al retirar aeropuertos, recorridos BFS/DFS, rutas optimas, la precarga idempotente
y el aeropuerto aislado. Tambien verifica la direccion de las conexiones directas.
