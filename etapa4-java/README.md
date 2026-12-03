# CEmestre — Etapa 4 (Paradigma Orientado a Objetos, Java)

> Parte 4 de 4 del proyecto [CEmestre](../README.md). Lee lo que escribió
> [`etapa3-prolog/`](../etapa3-prolog/) y el catálogo de
> [`etapa1-c/`](../etapa1-c/), y presenta los horarios en una interfaz gráfica.

Interfaz de escritorio para explorar las combinaciones de horario: lista las
**válidas** y las **rechazadas con su razón**, permite **ordenarlas** por un
criterio elegible y muestra la combinación elegida como **horario semanal**,
con un resumen de créditos sincronizado.

No genera combinaciones, no valida reglas y no recalcula choques: solo
integra y presenta lo que produjeron las etapas anteriores.

Integrantes: Jose, Pablo, Javier y Sebastián.

## Cómo ejecutar

Requiere un **JDK 17 o superior** (probado con Oracle JDK 19.0.2) y `make`
(en Windows, desde Git Bash). Las librerías vienen en `lib/`.

```bash
make          # compila bin/cemestre.jar
make run      # abre la interfaz con los datos de data/
make test     # corre las 36 pruebas
```

El programa es un único jar que se ejecuta con `java -jar`:

```bash
java -jar bin/cemestre.jar
```

Sin argumentos usa los archivos de `data/`. También se pueden indicar:

```bash
java -jar bin/cemestre.jar resultados.json catalogo_salida.json
```

Para correr **las cuatro etapas seguidas** y abrir la interfaz, desde la raíz
del repositorio:

```bash
make todo
make todo PREFERENCIAS=otras.json POLITICA=otra.pl HISTORIAL=otro.json
```

Los archivos intermedios quedan en `build/pipeline/`.

## Uso de la interfaz

| Zona | Qué permite |
|---|---|
| Izquierda | Filtrar (todas, válidas, rechazadas), elegir el criterio de orden y seleccionar una combinación. Cada tarjeta muestra el veredicto y su razón, los cursos, el valor del criterio y los créditos. |
| Centro | Horario semanal: cada clase muestra **código, nombre y número de grupo** en su día y hora. Al pasar el puntero se ve el detalle. Los días sin clases aparecen en gris. |
| Derecha | Veredicto y razón, qué curso quitar, resumen de créditos por carrera, medidas de la semana (resaltada la del criterio activo) y lista de cursos. |
| Arriba | Abrir otros resultados (`Ctrl+O`), abrir otro catálogo y recargar (`F5`) después de volver a correr las etapas anteriores. |

La lista se recorre con las flechas del teclado. Si un archivo no existe o
tiene un formato incorrecto se muestra un mensaje que dice qué falla y se
conservan los datos anteriores.

## Arquitectura

```mermaid
flowchart LR
    R["resultados.json<br/>(Prolog)"] --> AP[AdaptadorResultadosProlog]
    C["catalogo_salida.json<br/>(C)"] --> AC[AdaptadorCatalogoC]
    AC -->|Catalogo| AP
    AP -->|FabricaCombinaciones| M[Combinacion]
    M --> E[Explorador]
    S[CriterioOrden] --> E
    E -. notifica .-> L[PanelLista]
    E -. notifica .-> H[PanelHorario]
    E -. notifica .-> P[PanelResumen]
    L -->|filtra, ordena, selecciona| E
```

### Paquetes

| Paquete | Contenido |
|---|---|
| `cemestre` | `Main`: arma los objetos y abre la ventana. |
| `cemestre.modelo` | Dominio: `Curso`, `Grupo`, `Bloque`, `Dia`, `Catalogo`, `Seleccion`, `HorarioSemanal`, `Combinacion` y sus subclases, `Regla`. |
| `cemestre.datos` | Lectura de archivos: interfaces de fuente, adaptadores, fábrica y errores. |
| `cemestre.orden` | Criterios de orden. |
| `cemestre.explorador` | Estado de la exploración y la interfaz de observador. |
| `cemestre.ui` | Ventana y vistas Swing. |

El modelo, los datos, el orden y el explorador **no conocen la interfaz
gráfica**: no importan nada de `cemestre.ui` ni de Swing.

### Modelo de dominio y jerarquías

```mermaid
classDiagram
    class Combinacion {
        <<abstract>>
        -int id
        -List~Seleccion~ selecciones
        -HorarioSemanal horario
        +creditos() int
        +esValida()* boolean
        +estado()* String
        +motivo()* String
        +explicacion()* String
        +sugerencia()* String
    }
    Combinacion <|-- CombinacionValida
    Combinacion <|-- CombinacionRechazada
    CombinacionRechazada --> Regla
    Combinacion *-- "1..*" Seleccion
    Combinacion *-- HorarioSemanal
    Seleccion --> Curso
    Seleccion --> Grupo
    Catalogo o-- "*" Curso
    Curso *-- "*" Grupo
    Grupo *-- "*" Bloque
    Bloque --> Dia
```

**Encapsulamiento.** Los atributos son privados y finales, se leen con métodos
y las listas se copian con `List.copyOf`, así que un objeto no cambia después de
creado. El único estado mutable está en `Explorador`.

**Polimorfismo.** La interfaz llama `estado()`, `motivo()`, `explicacion()` y
`sugerencia()` sobre una `Combinacion` sin preguntar de qué subclase es. Lo
mismo con `CriterioOrden`: el explorador ordena con `comparador()` sin saber
cuál criterio es.

## Patrones de diseño

Se piden al menos dos de la lista, más Observer por ser grupo de 4. Se usan
tres y Observer.

### Adapter

**Dónde:** `datos/AdaptadorCatalogoC` y `datos/AdaptadorResultadosProlog`.

Los archivos de C y Prolog tienen su propio formato (horas `HHMM`, días como
letra, selecciones solo con código y grupo). El resto del programa pide un
`Catalogo` y una lista de `Combinacion` a las interfaces `FuenteCatalogo` y
`FuenteCombinaciones`; cada adaptador traduce un formato a esa interfaz. Si
una etapa cambiara de formato, solo cambia su adaptador.

```mermaid
classDiagram
    class FuenteCatalogo { <<interface>> +cargar() Catalogo }
    class FuenteCombinaciones { <<interface>> +cargar(Catalogo) List~Combinacion~ }
    FuenteCatalogo <|.. AdaptadorCatalogoC
    FuenteCombinaciones <|.. AdaptadorResultadosProlog
    AdaptadorCatalogoC ..> JsonDeC : adapta
    AdaptadorResultadosProlog ..> JsonDeProlog : adapta
    VentanaPrincipal ..> FuenteCatalogo
    VentanaPrincipal ..> FuenteCombinaciones
```

### Strategy

**Dónde:** `orden/CriterioOrden` y sus cuatro clases; las usa `Explorador`.

Cada criterio es un algoritmo intercambiable en tiempo de ejecución. Agregar uno
es escribir una clase y sumarla a la lista de `Main`; no se modifica el
explorador ni las vistas (el selector y el resumen lo muestran solos).

```mermaid
classDiagram
    class CriterioOrden {
        <<interface>>
        +nombre() String
        +valor(Combinacion) double
        +describir(Combinacion) String
        +comparador() Comparator
    }
    CriterioOrden <|.. MenosDias
    CriterioOrden <|.. MenosHuecos
    CriterioOrden <|.. InicioMasTemprano
    CriterioOrden <|.. DiaMasLiviano
    Explorador o-- CriterioOrden : estrategia actual
```

### Factory

**Dónde:** `datos/FabricaCombinaciones`, usada por el adaptador de Prolog.

Decide qué subclase de `Combinacion` crear según los campos `cumple` y `razon`,
y rechaza un veredicto contradictorio. Quien lee el archivo no usa `new` sobre
las subclases.

```mermaid
classDiagram
    FabricaCombinaciones ..> Combinacion : crear()
    Combinacion <|-- CombinacionValida
    Combinacion <|-- CombinacionRechazada
    AdaptadorResultadosProlog --> FabricaCombinaciones
```

### Observer (criterio de grupos de 4)

**Dónde:** `explorador/Explorador` (sujeto) y `ObservadorExplorador`, que
implementan `PanelLista`, `PanelHorario` y `PanelResumen`.

Al cambiar la selección, el criterio o el filtro, el explorador avisa a sus
observadores. Solo conoce la interfaz, así que **el modelo no sabe qué vistas
existen**. Las dos vistas sincronizadas que pide el enunciado son el **horario
semanal** y el **resumen de créditos**: ambas cambian a la vez sin conocerse
entre sí.

```mermaid
sequenceDiagram
    participant Usuario
    participant Lista as PanelLista
    participant E as Explorador
    participant H as PanelHorario
    participant R as PanelResumen
    Usuario->>Lista: elige una combinación
    Lista->>E: seleccionar(c)
    E->>Lista: alCambiarSeleccion(this)
    E->>H: alCambiarSeleccion(this)
    E->>R: alCambiarSeleccion(this)
```

## Criterios de orden

En todos, un valor menor queda primero y los empates siguen el orden de Racket.

| Criterio | Cómo se calcula |
|---|---|
| Menos días en el TEC | Cantidad de días con al menos una clase. |
| Menos huecos | Minutos libres entre clases de un mismo día. Un receso de hasta 10 minutos (9:20 a 9:30) no cuenta. |
| Hora promedio de inicio | Promedio de la hora de la primera clase de cada día, de menor a mayor. |
| Carga diaria más liviana (**criterio del grupo**) | Minutos de clase del día más cargado. Favorece repartir la carga y evita jornadas muy largas. |

## Entradas

| Archivo | Quién lo produce | Se usa |
|---|---|---|
| `data/resultados.json` | Etapa 3 (Prolog) | Combinaciones: pares curso-grupo, `cumple`, `razon` y `cursos_a_quitar`. |
| `data/catalogo_salida.json` | Etapa 1 (C) | Nombre, créditos, área, carreras y bloques de cada curso y grupo. |

El esquema está en [`data/data_doc.md`](data/data_doc.md). Las copias de `data/`
son las salidas actuales de las etapas anteriores.

## Decisiones de diseño

- **Swing con FlatLaf.** Swing viene en el JDK, así que `java -jar` funciona sin
  instalar módulos aparte (JavaFX los necesita). FlatLaf da una apariencia
  moderna y respeta la escala de la pantalla.
- **Catálogo de C como segunda entrada.** El enunciado lo permite. Prolog solo
  exporta código y grupo; el nombre y los bloques que el horario debe mostrar se
  toman del catálogo, sin repetirlos en las etapas intermedias.
- **Gson** para leer JSON, igual que la etapa 1 usa cJSON.
- **Reglas desconocidas.** Si en Prolog se agrega una regla, la interfaz la
  muestra con su nombre sin cambiar el código Java.
- **Horario proporcional.** La altura de cada bloque es proporcional a su
  duración y los días y horas visibles son los mismos para todas las
  combinaciones cargadas, para poder compararlas.
- **Accesibilidad.** El veredicto usa icono y texto además de color; los textos
  tienen contraste de al menos 4.5:1 (WCAG 2.2, criterio 1.4.3) y los cursos se
  distinguen con la paleta Okabe-Ito, pensada para daltonismo.
- **Usabilidad.** Lista y detalle en la misma pantalla; los cambios se ven al
  instante; cada combinación conserva su color por curso; los errores explican
  qué archivo y qué campo fallan (heurísticas de Nielsen: visibilidad del
  estado, reconocer antes que recordar y ayuda ante errores).

## Pruebas

| Archivo de `test/` | Qué prueba |
|---|---|
| `modelo/ModeloTest` | Medidas del horario, créditos, subclases y formatos. |
| `orden/CriteriosTest` | El orden de cada criterio y sus empates. |
| `explorador/ExploradorTest` | Notificaciones a dos vistas, filtro, orden y selección. |
| `datos/AdaptadoresTest` | Carga de los archivos reales y errores de formato. |

## Librerías

Las versiones y licencias están en [`lib/README.md`](lib/README.md).
