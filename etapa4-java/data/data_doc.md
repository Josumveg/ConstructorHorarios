# data/

Entradas de la etapa 4. Son copias de la salida de las etapas anteriores; la
etapa 4 no escribe archivos.

| Archivo | Quién lo produce |
|---|---|
| `resultados.json` | `etapa3-prolog` (`swipl main.pl`) |
| `catalogo_salida.json` | `etapa1-c`, el mismo que usa la etapa 2 |

Los dos deben venir de la misma corrida: cada curso y grupo de los resultados
se busca en el catálogo.

## `resultados.json`

```jsonc
{
  "combinaciones": [
    {
      "id": 1,                                   // posición en el archivo de Racket
      "selecciones": [ { "curso": "MI2101", "grupo": 1 } ],
      "cumple": false,
      "razon": "balance_carreras",               // null si cumple
      "cursos_a_quitar": []                      // códigos de curso
    }
  ]
}
```

Todos los campos son obligatorios. `cumple` y `razon` deben coincidir: si
cumple, `razon` es `null`.

## `catalogo_salida.json`

De cada curso se usan estos campos (el resto se ignora):

```jsonc
{
  "cursos": [
    {
      "codigo": "CE1106",
      "nombre": "Paradigmas de Programación",
      "creditos": 3,
      "area": "computacion",
      "carreras": ["Ingeniería en Computadores"],
      "grupos": [
        { "numero_grupo": 1,
          "bloques": [ { "dia": "K", "hora_inicio": 1700, "hora_fin": 1850 } ] }
      ]
    }
  ]
}
```

`dia` es `L`, `K` (martes), `M` (miércoles), `J`, `V` o `S`. Las horas vienen en
formato `HHMM`.
