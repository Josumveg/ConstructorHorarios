# CEmestre — Etapa 3 (Paradigma Lógico, Prolog)

> Parte 3 de 4 del proyecto [CEmestre](../README.md). Lee lo que produjo
> [`etapa2-racket/`](../etapa2-racket/) y escribe lo que va a leer la etapa 4
> (Java).

Programa en Prolog que evalúa cada combinación de horario generada por la
etapa 2 contra tres reglas de política académica (balance entre carreras,
límite por área e incompatibilidad) e indica si la cumple y, si no, **cuál es
la primera regla que viola**. Por ser grupo de 4, también calcula qué curso
podría quitarse de una combinación rechazada para que cumpla.

No genera combinaciones, no vuelve a filtrar por créditos y no tiene interfaz.

Integrantes: Jose, Pablo, Javier y Sebastián.

## Cómo ejecutar

Requiere [SWI-Prolog](https://www.swi-prolog.org) (probado con la 10.0.2) con
`swipl` en el PATH. `make` es opcional (en Windows, desde Git Bash). Los
comandos de abajo se corren desde `etapa3-prolog/`; si no se indican archivos,
`main.pl` usa los de su carpeta `data/`, así que también se puede ejecutar
desde otra ruta.

```bash
swipl main.pl
```

Escribe `data/resultados.json`. Con los datos del repositorio evalúa 60
combinaciones: 13 cumplen y 47 se rechazan por `balance_carreras` (27 de ellas
se pueden arreglar quitando un curso). Se pueden indicar los archivos de
combinaciones, política y salida:

```bash
swipl main.pl data/combinaciones.json data/politica.pl data/resultados.json
```

```bash
make          # carga los módulos (revisa la sintaxis)
make test     # corre las suites de tests/ (plunit)
```

`make test` corre las cinco suites (55 pruebas).

En SWI-Prolog 10 aparece un aviso de que `library(http/json)` cambió de
nombre; es inofensivo y se mantiene por compatibilidad con la 9.x.

Para probar las consultas de ejemplo de este documento, abrir `swipl` y cargar
primero los módulos y la política:

```prolog
?- ['src/carga', 'src/modelo', 'src/reglas', 'src/razon', 'src/sugerencia'].
?- cargar_politica('data/politica.pl').
```

## 2.1 Arquitectura del proyecto

Es un programa independiente: lee las combinaciones de Racket y un archivo de
política, y escribe un resultado.

```mermaid
flowchart TD
    A["combinaciones.json<br/>salida de la etapa 2, con área por curso"] --> C
    B["politica.pl<br/>parámetros de las reglas como hechos"] --> C
    C["carga<br/>hechos combinacion/2 y hechos de política"] --> D
    D["evaluacion<br/>recorre todas las combinaciones por backtracking"] --> E
    E["razon<br/>cumple, o primera regla violada"] --> F
    F["sugerencia<br/>curso a quitar"] --> G
    G["exportacion<br/>resultados.json"]
    R["reglas<br/>balance, área, incompatibilidad"] -.usadas por.-> E
```

`main.pl` encadena los módulos:

```prolog
ejecutar(RutaCombinaciones, RutaPolitica, RutaSalida) :-
    cargar_politica(RutaPolitica),
    cargar_combinaciones(RutaCombinaciones),
    evaluar_todas(Resultados),
    exportar_resultados(RutaSalida, Resultados).
```

### Estructura de archivos

```
.
├── main.pl                   # punto de entrada: encadena los módulos
├── src/
│   ├── modelo.pl             # términos y accesores
│   ├── carga.pl              # JSON y política -> hechos
│   ├── reglas.pl             # las tres reglas de política
│   ├── razon.pl              # primera regla violada y cumple/1
│   ├── sugerencia.pl         # curso a quitar (grupos de 4)
│   ├── evaluacion.pl         # recorrido de las combinaciones
│   └── exportacion.pl        # resultados -> JSON
├── tests/                    # una suite plunit por módulo y sus datos
├── data/
│   ├── combinaciones.json    # entrada: salida de la etapa 2
│   ├── politica.pl           # entrada: parámetros como hechos
│   └── data_doc.md           # esquema de los archivos
└── Makefile
```

### Entradas y salida

El esquema completo está en [`data/data_doc.md`](data/data_doc.md).

| Archivo | Rol |
|---|---|
| `data/combinaciones.json` | Entrada. Salida de la etapa 2 con los campos `curso`, `grupo`, `creditos`, `carreras` y `area` por selección. Hoy tiene 60 combinaciones. |
| `data/politica.pl` | Entrada. Porcentaje máximo por carrera, máximo de cursos por área, pares incompatibles y orden de las reglas, como hechos. |
| `data/resultados.json` | Salida. Por combinación: pares curso-grupo, si cumple y la razón. Contrato con la etapa 4. |

### Extensión de las etapas 1 y 2

Se agregó el campo `area` y se amplió el catálogo, sin modificar la lógica ya
construida (choques, requisitos, candidatos, generación y filtros).

| Etapa | Cambio |
|---|---|
| 1 (C) | Campo `area` en `Curso`: constante `MAX_LONG_AREA`, lectura obligatoria en `carga.c` y escritura en `exportacion.c`. El catálogo pasó a **8 semestres por carrera** (85 cursos), con horarios de la Guía de Horarios, campus Cartago. |
| 2 (Racket) | `area` en el struct `curso`, en la lectura y en cada selección exportada. |

Las pruebas de C y las 59 de Racket pasan. Los casos encontrados al ampliar el
catálogo (electivas sin horario, requisitos distintos entre planes) están en
[`etapa1-c/data/data_doc.md`](../etapa1-c/data/data_doc.md).

## 2.2 Decisiones de diseño

### 2.2.1 Modelado, área, pares incompatibles y orden de las reglas

**Decisión 1 — Cómo se modelan las combinaciones.** Cada combinación es un
hecho `combinacion(Id, Cursos)`, y `Cursos` es una lista de términos
`curso(Codigo, Grupo, Creditos, Carreras, Area)`. `Id` es la posición de la
combinación en el archivo de Racket. `Carreras` es una lista porque un curso
puede ser de las dos carreras. Los hechos se crean con `assertz` **solo al
cargar el archivo de entrada**; todo lo demás trabaja con argumentos y
unificación. Las reglas reciben la lista `Cursos` y no el `Id`, así que se
pueden probar sin cargar nada.

**Decisión 2 — Cómo se asigna el área.** Por **disciplina del contenido del
curso**, con 6 áreas fijas. Casi siempre coincide con el prefijo del código (el
departamento que lo imparte), y se documentan las excepciones.

| Área | Cursos | Ejemplos de los planes |
|---|---|---|
| `matematica` (11) | `MA`, `CM`, Probabilidad y Estadística y Análisis Numérico | `MA1102` Cálculo, `MA1403` Matemática Discreta, `CM3207` Métodos Numéricos, `PI2610` Probabilidad y Estadística I |
| `fisica_quimica` (10) | `FI`, `QU`, `ME` | `FI1101` Física General I, `QU1107` Química Básica II, `ME2208` Ciencias de los Materiales |
| `computacion` (19) | `CA`, los `CE` de software y arquitectura, y los `PI` de informática | `CE1101` Introducción a la Programación, `CE3101` Bases de Datos, `CE5301` Redes de Computadores, `PI3407` Computación Industrial |
| `electronica` (8) | `EL` y los `CE` de circuitos, diseño digital y señales | `EL2113` Circuitos en Corriente Continua, `CE2201` Laboratorio de Circuitos, `CE1112` Taller de Señales Mixtas |
| `industrial` (22) | `PI`, `MI`, `SO`, `AE` | `PI3501` Costos Industriales I, `MI2101` Dibujo Técnico, `PI4307` Control de Calidad, `AE4208` Desarrollo de Emprendedores |
| `humanidades` (15) | `CI`, `CS`, `SE`, `FH` | `CI1106` Comunicación Escrita, `CS4402` Seminario de Estudios Costarricenses, `SE1100` Actividad Cultural I |

Excepciones al prefijo: `PI2609`, `PI2610` y `PI3612` (Probabilidad y
Estadística) son `matematica`; `CE1111` (Análisis Numérico) es `matematica`,
igual que `CM3207`; `PI3407` y `PI3403` (computación e información) son
`computacion`; `CE2201`, `CE3201`, `CE1109`, `CE1110` y `CE1112` son
`electronica`. `AE4208` es de Administración de Empresas y se asignó a
`industrial` por ser un curso de gestión. El área se define en el catálogo de C
y Racket solo la propaga.

**Decisión 3 — Reparto de créditos de un curso compartido.** Un curso de las
dos carreras reparte sus créditos **en partes iguales** entre ellas para la
regla de balance. Así los porcentajes de las carreras suman 100 % de los
créditos de la combinación. El cálculo usa racionales (`rdiv`) y compara con
multiplicaciones (`CreditosCarrera * 100 > Maximo * Total`), sin floats. El
caso que motivó esta decisión está en 2.2.2.

Los máximos son inclusivos: una carrera con exactamente el 70 % o un área con
exactamente 2 cursos **cumple**; solo se viola al superarlos.

**Decisión 4 — Pares incompatibles.** Se declaran cuatro pares entre cursos de
los dos planes que cubren la misma materia:

| Par | Por qué |
|---|---|
| `PI2609` / `PI2610` | Probabilidad y Estadística (Computadores) y Probabilidad y Estadística I (Producción Industrial): la misma materia con distinto código. |
| `CI1407` / `CI1106` | Habilidades de Comunicación en Ingeniería (Computadores) y Comunicación Escrita (Producción Industrial): los dos son el curso de comunicación de su plan. |
| `SE1400` / `SE1100` | La Actividad Cultural-Deportiva cubre la Actividad Cultural I. |
| `PI5516` / `PI3501` | Ingeniería Económica (Computadores) y Costos Industriales I (Producción Industrial): análisis de costos en ambos. |

La política declara cada par en un solo sentido y `incompatibles/2` resuelve la
simetría.

**Decisión 5 — La política son hechos, incluido el orden.** El porcentaje por
carrera, el máximo por área, los pares y el orden de revisión
(`orden_reglas/1`) están en `data/politica.pl`. Ninguna regla tiene un número o
un par escrito en el código, así que se pueden cambiar sin tocarlo.

El orden por defecto va **de lo general a lo particular**: primero el balance
entre carreras, que depende de todos los cursos de la combinación; después el
límite por área, que depende de un grupo de cursos; y al final la
incompatibilidad, que depende de un solo par.

La lista de pares puede quedar vacía. Si falta `max_porcentaje_carrera`,
`max_cursos_area` u `orden_reglas`, o el archivo tiene un error de sintaxis, la
carga se detiene con un mensaje en vez de evaluar con la política incompleta.
Para agregar una regla se escribe su cláusula `viola/2` en `reglas.pl` y su
nombre en `orden_reglas/1`; la exportación usa ese nombre como razón.

#### Un caso donde el orden de las reglas cambia la razón

Con estas preferencias, Racket genera combinaciones de 7 créditos con
`QU1107`, `FI2103` y `QU1104`:

```json
{ "creditos_min": 7, "creditos_max": 7,
  "intereses": [ { "codigo": "QU1107", "grupos": [1, 2, 3, 4, 5] },
                 { "codigo": "FI2103", "grupos": [1, 2, 3, 4, 5] },
                 { "codigo": "QU1104", "grupos": [1, 2, 3, 4, 5] } ] }
```

La primera (`QU1107` grupo 1, `FI2103` grupo 2, `QU1104` grupo 1) viola dos
reglas a la vez: los tres cursos son solo de Producción Industrial (100 % >
70 %) y los tres son de `fisica_quimica` (3 > 2).

| Orden de las reglas | Razón reportada |
|---|---|
| `[balance_carreras, limite_area, incompatibilidad]` | `balance_carreras` |
| `[limite_area, balance_carreras, incompatibilidad]` | `limite_area` |

```prolog
?- _C = [curso('QU1107', 1, 3, ['Ingeniería en Producción Industrial'], fisica_quimica),
         curso('FI2103', 2, 3, ['Ingeniería en Producción Industrial'], fisica_quimica),
         curso('QU1104', 1, 1, ['Ingeniería en Producción Industrial'], fisica_quimica)],
   primera_violacion([balance_carreras, limite_area, incompatibilidad], _C, R1),
   primera_violacion([limite_area, balance_carreras, incompatibilidad], _C, R2).
R1 = balance_carreras,
R2 = limite_area.
```

#### Razón de rechazo: corte y negación por falla

**Decisión 6 — La razón es la primera regla violada del orden.**
`primera_violacion/3` recibe el orden como argumento y usa **corte**;
`cumple/1` es la **negación por falla** de `primera_violacion/2`.

```prolog
primera_violacion([R0|_], Cursos, Regla) :-
    viola(R0, Cursos),
    !,
    Regla = R0.
primera_violacion([_|Resto], Cursos, Regla) :-
    primera_violacion(Resto, Cursos, Regla).

cumple(Cursos) :-
    \+ primera_violacion(Cursos, _).
```

- **Por qué el corte.** El enunciado pide *una* razón. Sin el corte, al pedir
  más soluciones se seguiría con la segunda cláusula y saldrían también las
  reglas siguientes que se violan. El corte las descarta y el predicado queda
  determinista.
- **Por qué importa el orden de las cláusulas.** La primera prueba la regla que
  está a la cabeza del orden y la segunda solo se usa si esa no se viola.
  Invertidas, la recursión avanzaría hasta el final antes de probar nada y la
  primera respuesta sería la *última* regla violada (en el caso anterior,
  `limite_area`).
- **Por qué la salida se unifica después del corte.** Si la cabeza fuera
  `primera_violacion([R|_], Cursos, R)`, preguntar por `limite_area` en el caso
  anterior se saltaría el balance y respondería `true`. Al unificar `Regla`
  después del corte responde `false`, que es lo correcto. `evaluar/2` sigue el
  mismo patrón y así una combinación rechazada no puede salir también como
  `cumple`.
- **Por qué negación por falla.** Una combinación cumple cuando no se puede
  demostrar ninguna violación. Así las reglas se escriben una sola vez
  (`viola/2`) y no hay una versión "al revés" que pueda contradecirlas.
  `cumple/1` siempre se llama con `Cursos` conocido y solo verifica.

#### Curso a quitar (grupos de 4)

**Decisión 7 — Se devuelven todos los cursos que sirven.**
`cursos_a_quitar/2` da todos los cursos que, quitados de uno en uno, dejan la
combinación cumpliendo las reglas. **Reutiliza `cumple/1`**, sin duplicar
ninguna regla.

```prolog
cursos_a_quitar(Cursos, Codigos) :-
    cumple(Cursos),
    !,
    Codigos = [].
cursos_a_quitar(Cursos, Codigos) :-
    findall(Codigo,
            ( select(Curso, Cursos, Resto),
              Resto \== [],
              cumple(Resto),
              curso_codigo(Curso, Codigo) ),
            Codigos).
```

- Si la combinación ya cumple no hay nada que sugerir.
- `select/3` saca un curso a la vez por backtracking y `findall/3` junta los
  que arreglan la combinación.
- Quitar el único curso dejaría un horario vacío, así que no cuenta.
- La lista queda vacía cuando ningún curso por sí solo la arregla.

Resultados con las combinaciones de `tests/ejemplos.pl`:

| Combinación | Razón | A quitar | Por qué |
|---|---|---|---|
| `a_cumple` | — | `[]` | Ya cumple. |
| `b_balance` | `balance_carreras` | `[]` | Quitando cualquiera sigue 100 % de una carrera. |
| `c_area` | `limite_area` | `['FI1201']` | Sin `FI1201` quedan 2 cursos del área y el balance se mantiene; quitar otro curso deja 3 del área o rompe el balance. |
| `d_incompatibilidad` | `incompatibilidad` | `['CI1407', 'CI1106']` | Cualquiera de los dos rompe el par. |
| `e_orden` | `balance_carreras` | `[]` | Quitando cualquiera sigue siendo de una sola carrera. |

### 2.2.2 Caso límite real: un curso compartido

**El caso.** El catálogo tiene 17 cursos que pertenecen a las dos carreras,
como `MA2105` Ecuaciones Diferenciales (4 créditos). Con las preferencias
`CE1107`, `MI2101` y `MA2105` y 11 créditos, Racket genera combinaciones como
esta:

| Curso | Créditos | Carrera |
|---|---|---|
| `CE1107` | 4 | Computadores |
| `MI2101` | 3 | Producción Industrial |
| `MA2105` | 4 | las dos |

Si `MA2105` contara completo para cada carrera, Computadores tendría 8 de 11
créditos (72,7 %) y Producción Industrial 7 de 11 (63,6 %). Los porcentajes
suman 136 % y la combinación se rechazaría por balance, aunque entre las dos
carreras solo hay un crédito de diferencia.

**Cómo se resolvió.** Los créditos de un curso compartido se reparten en partes
iguales (decisión 3): Computadores queda con 6 de 11 (54,5 %) y Producción
Industrial con 5 de 11 (45,5 %). Los porcentajes suman 100 % y la combinación
**cumple**. `creditos_carrera/3` usa racionales, así que un curso de 3 créditos
aporta exactamente 3/2 a cada carrera.

```prolog
?- _C = [curso('CE1107', 1, 4, ['Ingeniería en Computadores'], computacion),
         curso('MI2101', 1, 3, ['Ingeniería en Producción Industrial'], industrial),
         curso('MA2105', 1, 4, ['Ingeniería en Computadores',
                                'Ingeniería en Producción Industrial'], matematica)],
   evaluar(_C, Veredicto).
Veredicto = cumple.
```

### 2.2.3 Formato del archivo de salida

El formato elegido es **JSON**: un arreglo `combinaciones` con un objeto por
combinación (esquema en [`data/data_doc.md`](data/data_doc.md)).
`exportacion.pl` convierte cada resultado en un diccionario y escribe el
documento en UTF-8 con `json_write_dict/3`.

```json
{ "id": 1,
  "selecciones": [ { "curso": "MI2101", "grupo": 1 },
                   { "curso": "QU1107", "grupo": 2 },
                   { "curso": "FI2103", "grupo": 2 } ],
  "cumple": false,
  "razon": "balance_carreras",
  "cursos_a_quitar": [] }
```

- **Lo consume Java.** JSON representa directamente la lista de pares
  curso-grupo (arreglo de objetos), el booleano `cumple` (`true`/`false`) y la
  ausencia de razón (`null`), sin escribir un lector propio.
- **Continuidad.** Es el mismo formato que escriben las etapas 1 y 2, y
  SWI-Prolog lo genera con `library(http/json)`.
- **Campos del enunciado.** `selecciones` (pares `curso` y `grupo`), `cumple` y
  `razon`.
- **Campos agregados.** `id`, la posición en el archivo de Racket, que
  identifica cada combinación en la interfaz de Java y permite rastrearla hasta
  la etapa anterior; y `cursos_a_quitar`, el resultado del criterio de grupos
  de 4. Los créditos y bloques no se repiten: Java los toma del catálogo de C
  con el código y el número de grupo.

## 2.3 Representación de datos y predicados principales

### Términos

| Término | Para qué existe |
|---|---|
| `curso(Codigo, Grupo, Creditos, Carreras, Area)` | Un par curso-grupo de una combinación. |
| `combinacion(Id, Cursos)` | Una combinación de Racket. Es un hecho dinámico que solo crea la carga. |
| `resultado(Id, Cursos, Cumple, Razon, CursosAQuitar)` | El veredicto de una combinación, para la exportación. |

### Hechos de política

```prolog
max_porcentaje_carrera('Ingeniería en Computadores', 70).
max_porcentaje_carrera('Ingeniería en Producción Industrial', 70).
max_cursos_area(2).
par_incompatible('PI2609', 'PI2610').
orden_reglas([balance_carreras, limite_area, incompatibilidad]).
```

### Predicados principales

| Predicado | Qué hace |
|---|---|
| `cargar_politica(+Ruta)` | Revisa la sintaxis, consulta la política en el módulo `user` y exige los hechos obligatorios. |
| `cargar_combinaciones(+Ruta)` | Deja cada combinación como un hecho `combinacion/2`. |
| `viola(?Regla, +Cursos)` | Tiene éxito si la combinación viola la regla. |
| `viola_balance/1`, `viola_area/1`, `viola_incompatibilidad/1` | Las tres reglas. |
| `creditos_carrera(+Cursos, ?Carrera, ?Creditos)` | Créditos que aporta cada carrera. |
| `incompatibles(?A, ?B)` | Relación simétrica de incompatibilidad. |
| `primera_violacion(+Orden, +Cursos, -Regla)` | Primera regla violada según un orden. `primera_violacion/2` usa el de la política. |
| `cumple(+Cursos)`, `evaluar(+Cursos, -Veredicto)` | Veredicto: `cumple` o `viola(Regla)`. |
| `cursos_a_quitar(+Cursos, -Codigos)` | Cursos que, quitados de uno en uno, arreglan la combinación. |
| `evaluar_combinacion(+Combinacion, -Resultado)` | Arma el `resultado/5` de una combinación. |
| `evaluar_todas(-Resultados)` | Recorre por backtracking todos los hechos `combinacion/2` y junta sus resultados con `findall/3`. |
| `exportar_resultados(+Ruta, +Resultados)` | Escribe el archivo de salida. |

### Carga de los datos

`carga.pl` es el único módulo que ve JSON y el único que usa `assertz`.

- Lee el JSON en UTF-8 con `json_read_dict/2` y convierte **todas** las
  combinaciones antes de guardarlas, para no dejar la carga a medias si una
  viene mal.
- Solo usa `curso`, `grupo`, `creditos`, `carreras` y `area`.
- Los strings pasan a átomos con `atom_string/2`, así los códigos y las carreras
  unifican con los hechos de la política.
- Da error si el archivo no existe, si el JSON está mal formado o si falta un
  campo (por ejemplo `area`).

```prolog
?- cargar_combinaciones('data/combinaciones.json'), combinacion(1, Cursos).
Cursos = [curso('MI2101', 1, 3, ['Ingeniería en Producción Industrial'], industrial),
          curso('QU1107', 2, 3, ['Ingeniería en Producción Industrial'], fisica_quimica),
          curso('FI2103', 2, 3, ['Ingeniería en Producción Industrial'], fisica_quimica)].
```

### Consultas en más de un modo

**`incompatibles(?A, ?B)`** verifica un par, busca los incompatibles de un curso
o enumera todos los pares:

```prolog
?- incompatibles('CI1407', 'CI1106').     % verificar
true.

?- incompatibles('CI1106', X).            % buscar, con la simetría
X = 'CI1407'.

?- incompatibles('CE1106', X).            % curso sin incompatibles
false.

?- incompatibles(A, B).                   % enumerar: 8, cada par en ambos sentidos
A = 'PI2609', B = 'PI2610' ;
A = 'CI1407', B = 'CI1106' ;
...
```

**`viola(?Regla, +Cursos)`** verifica una regla concreta o enumera las reglas
que viola una combinación (se omite en la respuesta la lista `_C`):

```prolog
?- _C = [curso('QU1107', 1, 3, ['Ingeniería en Producción Industrial'], fisica_quimica),
         curso('FI2103', 2, 3, ['Ingeniería en Producción Industrial'], fisica_quimica),
         curso('QU1104', 1, 1, ['Ingeniería en Producción Industrial'], fisica_quimica)],
   viola(Regla, _C).                      % enumerar
Regla = balance_carreras ;
Regla = limite_area.
```

Con la misma lista, `viola(limite_area, _C)` responde `true` (verificar) y
`viola(incompatibilidad, _C)` responde `false`.

**`creditos_carrera(+Cursos, ?Carrera, ?Creditos)`** calcula los créditos de
una carrera dada o enumera cada carrera de la combinación con los suyos:

```prolog
?- _C = [curso('CE1107', 1, 4, ['Ingeniería en Computadores'], computacion),
         curso('MA2105', 1, 4, ['Ingeniería en Computadores',
                                'Ingeniería en Producción Industrial'], matematica)],
   creditos_carrera(_C, 'Ingeniería en Computadores', Creditos).    % carrera dada
Creditos = 6.

?- _C = [curso('CE1107', 1, 4, ['Ingeniería en Computadores'], computacion),
         curso('MA2105', 1, 4, ['Ingeniería en Computadores',
                                'Ingeniería en Producción Industrial'], matematica)],
   creditos_carrera(_C, Carrera, Creditos).                         % enumerar
Carrera = 'Ingeniería en Computadores',
Creditos = 6 ;
Carrera = 'Ingeniería en Producción Industrial',
Creditos = 2.
```
