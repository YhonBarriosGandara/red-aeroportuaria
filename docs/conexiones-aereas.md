# Grafo dirigido de conexiones aereas

El grafo tiene 13 aeropuertos y 23 conexiones dirigidas. Cada etiqueta indica
la distancia en kilometros; una ruta de regreso solo existe cuando aparece como
otra arista.

```mermaid
flowchart LR
    BOG["BOG"]
    CTG["CTG"]
    MDE["MDE"]
    CLO["CLO"]
    BAQ["BAQ"]
    LET["LET (aislado)"]
    LIM["LIM"]
    GRU["GRU"]
    MIA["MIA"]
    JFK["JFK"]
    ATL["ATL"]
    MAD["MAD"]
    BCN["BCN"]

    BOG -->|655 km| CTG
    CTG -->|655 km| BOG
    BOG -->|240 km| MDE
    MDE -->|240 km| BOG
    BOG -->|285 km| CLO
    CLO -->|285 km| BOG
    BOG -->|700 km| BAQ
    BAQ -->|700 km| BOG
    BAQ -->|100 km| CTG
    CLO -->|330 km| MDE
    MDE -->|465 km| CTG
    BOG -->|1890 km| LIM
    LIM -->|1890 km| BOG
    BOG -->|4335 km| GRU
    LIM -->|3465 km| GRU
    BOG -->|4000 km| JFK
    CTG -->|1760 km| MIA
    MIA -->|1760 km| CTG
    MIA -->|1755 km| JFK
    JFK -->|1755 km| MIA
    MIA -->|960 km| ATL
    JFK -->|5765 km| MAD
    MAD -->|505 km| BCN
```

`LET` se conserva sin aristas para validar consultas sin ruta. En la red inicial,
la ruta de menos tramos de `BAQ` a `JFK` es `BAQ -> BOG -> JFK` (4.700 km);
Dijkstra encuentra `BAQ -> CTG -> MIA -> JFK` (3.615 km).
