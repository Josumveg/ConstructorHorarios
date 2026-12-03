:- module(exportacion, [resultado_a_dict/2,
                        exportar_resultados/2]).

% Escribe el JSON que lee la etapa 4 (esquema en data/data_doc.md).

:- use_module(library(http/json)).
:- use_module(modelo).
:- use_module(library(apply)).

resultado_a_dict(resultado(Id, Cursos, Cumple, Razon, CursosAQuitar),
                 Dict) :-
    maplist(curso_a_dict, Cursos, Selecciones),
    razon_a_json(Razon, RazonJSON),
    maplist(atom_string, CursosAQuitar, CodigosJSON),
    Dict = _{
        id: Id,
        selecciones: Selecciones,
        cumple: Cumple,
        razon: RazonJSON,
        cursos_a_quitar: CodigosJSON
    }.

curso_a_dict(Curso, Dict) :-
    curso_codigo(Curso, Codigo),
    curso_grupo(Curso, Grupo),
    atom_string(Codigo, CodigoJSON),
    Dict = _{curso: CodigoJSON, grupo: Grupo}.

% Una combinacion aceptada no tiene razon de rechazo. Las demas razones se
% escriben con el nombre de la regla, asi sirve tambien para reglas nuevas.
razon_a_json(ninguna, null) :- !.
razon_a_json(Regla, Texto) :-
    atom_string(Regla, Texto).

exportar_resultados(Ruta, Resultados) :-
    maplist(resultado_a_dict, Resultados, Diccionarios),
    Documento = _{combinaciones: Diccionarios},
    setup_call_cleanup(
        open(Ruta, write, Salida, [encoding(utf8)]),
        ( json_write_dict(Salida, Documento, [width(80), step(2)]),
          nl(Salida)
        ),
        close(Salida)
    ).
