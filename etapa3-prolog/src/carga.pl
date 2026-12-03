:- module(carga, [cargar_politica/1,
                  cargar_combinaciones/1,
                  json_a_curso/2,
                  json_a_combinacion/3]).

% La politica es un archivo de hechos y las combinaciones vienen en el JSON
% de Racket. Es el unico modulo con assertz, porque solo carga la entrada.

:- use_module(library(http/json)).
:- use_module(modelo).

% La lista de pares incompatibles puede quedar vacia.
:- dynamic user:par_incompatible/2.

% Revisa la sintaxis antes de consultar: consult/1 solo avisa y seguiria con
% la politica incompleta.
cargar_politica(Ruta) :-
    setup_call_cleanup(
        open(Ruta, read, Flujo, [encoding(utf8)]),
        revisar_sintaxis(Flujo),
        close(Flujo)),
    consult(user:Ruta),
    exigir_hecho(max_porcentaje_carrera/2),
    exigir_hecho(max_cursos_area/1),
    exigir_hecho(orden_reglas/1).

revisar_sintaxis(Flujo) :-
    read_term(Flujo, Termino, []),
    (   Termino == end_of_file
    ->  true
    ;   revisar_sintaxis(Flujo)
    ).

exigir_hecho(Nombre/Aridad) :-
    (   current_predicate(user:Nombre/Aridad)
    ->  true
    ;   throw(error(existence_error(hecho_de_politica, Nombre/Aridad), _))
    ).

% Convierte todo el archivo antes de guardar, para no dejar la carga a medias
% si una combinacion viene mal.
cargar_combinaciones(Ruta) :-
    leer_json(Ruta, Json),
    campo(Json, combinaciones, Diccionarios),
    json_a_combinaciones(Diccionarios, 1, Combinaciones),
    retractall(modelo:combinacion(_, _)),
    guardar_combinaciones(Combinaciones).

leer_json(Ruta, Json) :-
    setup_call_cleanup(
        open(Ruta, read, Flujo, [encoding(utf8)]),
        json_read_dict(Flujo, Json),
        close(Flujo)).

json_a_combinaciones([], _, []).
json_a_combinaciones([Diccionario|Resto], Id, [Combinacion|Combinaciones]) :-
    json_a_combinacion(Diccionario, Id, Combinacion),
    SiguienteId is Id + 1,
    json_a_combinaciones(Resto, SiguienteId, Combinaciones).

guardar_combinaciones([]).
guardar_combinaciones([Combinacion|Resto]) :-
    assertz(modelo:Combinacion),
    guardar_combinaciones(Resto).

json_a_combinacion(Diccionario, Id, combinacion(Id, Cursos)) :-
    campo(Diccionario, selecciones, Selecciones),
    maplist(json_a_curso, Selecciones, Cursos).

json_a_curso(Diccionario, curso(Codigo, Grupo, Creditos, Carreras, Area)) :-
    campo(Diccionario, curso, TextoCodigo),
    campo(Diccionario, grupo, Grupo),
    campo(Diccionario, creditos, Creditos),
    campo(Diccionario, carreras, TextoCarreras),
    campo(Diccionario, area, TextoArea),
    atom_string(Codigo, TextoCodigo),
    maplist(atom_string, Carreras, TextoCarreras),
    atom_string(Area, TextoArea).

% Campo obligatorio: si falta, el error dice cual es.
campo(Diccionario, Clave, Valor) :-
    (   get_dict(Clave, Diccionario, Encontrado)
    ->  Valor = Encontrado
    ;   throw(error(existence_error(campo, Clave), _))
    ).
