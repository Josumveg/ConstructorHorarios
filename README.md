# CEmestre — constructor de horarios

Sistema que ayuda a un estudiante del TEC a armar su horario de matrícula,
validando requisitos, correquisitos y choques de horario entre cursos. Se
construye a lo largo del semestre en 4 etapas, cada una en un paradigma y
lenguaje distinto, donde cada etapa lee el archivo que produjo la anterior.

**El sistema NO es un único ejecutable.** Cada etapa es un programa
independiente que lee y escribe archivos; el formato de salida de una etapa
es el contrato de entrada de la siguiente. Por eso el repositorio está
organizado en una carpeta por etapa/lenguaje.

## Etapas

Cada carpeta tiene su propio README, con la arquitectura, las decisiones de
diseño y cómo compilar, ejecutar y probar.

| # | Etapa | Lenguaje | Paradigma | Funcionalidad |
|---|-------|----------|-----------|----------------|
| 1 | [`etapa1-c/`](etapa1-c/README.md) | C | Imperativo | Construye el catálogo de cursos y calcula, para cada uno, si tiene choque de horario con otros y si el estudiante cumple sus requisitos. |
| 2 | [`etapa2-racket/`](etapa2-racket/README.md) | Racket | Funcional | Genera, con streams, las combinaciones de horario sin choques y las filtra por rango de créditos. |
| 3 | [`etapa3-prolog/`](etapa3-prolog/README.md) | Prolog | Lógico | Evalúa cada combinación contra reglas de política académica e indica si la cumple o cuál es la primera regla que viola. |
| 4 | Pendiente | Java | Orientado a objetos | Integra el resultado final y lo presenta al usuario. |

## Equipo

Jose, Pablo, Javier y Sebastián.
