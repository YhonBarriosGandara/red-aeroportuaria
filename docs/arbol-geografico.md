# Arbol geografico de la red

Jerarquia generada a partir de los datos precargados por `SistemaRedAeroportuaria`.
Incluye la raiz y las 34 ubicaciones reales distribuidas en cinco niveles.

```mermaid
flowchart TD
    RG["RED-GLOBAL<br/>Red Aeroportuaria Global"]

    RS["REG-SAM<br/>America del Sur"]
    RN["REG-NAM<br/>America del Norte"]
    RE["REG-EUR<br/>Europa"]
    RG --> RS
    RG --> RN
    RG --> RE

    COL["PA-COL<br/>Colombia"]
    PER["PA-PER<br/>Peru"]
    BRA["PA-BRA<br/>Brasil"]
    USA["PA-USA<br/>Estados Unidos"]
    ESP["PA-ESP<br/>Espana"]
    RS --> COL
    RS --> PER
    RS --> BRA
    RN --> USA
    RE --> ESP

    BOGC["CIU-BOG<br/>Bogota"]
    CTGC["CIU-CTG<br/>Cartagena"]
    MDEC["CIU-MDE<br/>Medellin"]
    CLOC["CIU-CLO<br/>Cali"]
    BAQC["CIU-BAQ<br/>Barranquilla"]
    LETC["CIU-LET<br/>Leticia"]
    LIMC["CIU-LIM<br/>Lima"]
    GRUC["CIU-GRU<br/>Sao Paulo"]
    MIAC["CIU-MIA<br/>Miami"]
    JFKC["CIU-JFK<br/>Nueva York"]
    ATLC["CIU-ATL<br/>Atlanta"]
    MADC["CIU-MAD<br/>Madrid"]
    BCNC["CIU-BCN<br/>Barcelona"]
    COL --> BOGC
    COL --> CTGC
    COL --> MDEC
    COL --> CLOC
    COL --> BAQC
    COL --> LETC
    PER --> LIMC
    BRA --> GRUC
    USA --> MIAC
    USA --> JFKC
    USA --> ATLC
    ESP --> MADC
    ESP --> BCNC

    BOG["BOG<br/>El Dorado"]
    CTG["CTG<br/>Rafael Nunez"]
    MDE["MDE<br/>Jose Maria Cordova"]
    CLO["CLO<br/>Alfonso Bonilla Aragon"]
    BAQ["BAQ<br/>Ernesto Cortissoz"]
    LET["LET<br/>Alfredo Vasquez Cobo"]
    LIM["LIM<br/>Jorge Chavez"]
    GRU["GRU<br/>Guarulhos"]
    MIA["MIA<br/>Miami International"]
    JFK["JFK<br/>John F. Kennedy"]
    ATL["ATL<br/>Hartsfield-Jackson"]
    MAD["MAD<br/>Adolfo Suarez Madrid-Barajas"]
    BCN["BCN<br/>Barcelona-El Prat"]
    BOGC --> BOG
    CTGC --> CTG
    MDEC --> MDE
    CLOC --> CLO
    BAQC --> BAQ
    LETC --> LET
    LIMC --> LIM
    GRUC --> GRU
    MIAC --> MIA
    JFKC --> JFK
    ATLC --> ATL
    MADC --> MAD
    BCNC --> BCN
```

La raiz esta en el nivel 0; los aeropuertos estan en el nivel 4. La altura del
arbol se mide en aristas y es 4.
