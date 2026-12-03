:- module(ejemplos, [carrera/2,
                     ejemplo/3,
                     esperado/4,
                     ruta_datos/2,
                     ruta_ejemplo/2,
                     politica_ejemplo/0]).

% Datos de prueba: las 5 combinaciones de combinaciones_ejemplo.json, con la
% politica de data/politica.pl.
%   a_cumple            cumple
%   b_balance           todos los cursos son de una sola carrera
%   c_area              3 cursos de fisica_quimica
%   d_incompatibilidad  trae CI1407 y CI1106
%   e_orden             viola balance y area: la razon depende del orden
%
% Los acentos van escapados para no depender del encoding del archivo.

carrera(ce, 'Ingenier\x00ED\a en Computadores').
carrera(pi, 'Ingenier\x00ED\a en Producci\x00F3\n Industrial').

% curso_ej(+Codigo, +Grupo, +Creditos, +ClavesCarrera, +Area, -Curso)
curso_ej(Codigo, Grupo, Creditos, Claves, Area,
         curso(Codigo, Grupo, Creditos, Carreras, Area)) :-
    maplist(carrera, Claves, Carreras).

% ejemplo(?Id, ?Nombre, ?Cursos): coincide con tests/combinaciones_ejemplo.json
ejemplo(1, a_cumple, [C1, C2]) :-
    curso_ej('CE1106', 1, 3, [ce], computacion, C1),
    curso_ej('MI2101', 1, 3, [pi], industrial, C2).
ejemplo(2, b_balance, [C1, C2, C3]) :-
    curso_ej('MI2101', 1, 3, [pi], industrial, C1),
    curso_ej('QU1107', 2, 3, [pi], fisica_quimica, C2),
    curso_ej('CI1106', 1, 2, [pi], humanidades, C3).
ejemplo(3, c_area, [C1, C2, C3, C4]) :-
    curso_ej('CE1106', 2, 3, [ce], computacion, C1),
    curso_ej('QU1106', 1, 3, [ce, pi], fisica_quimica, C2),
    curso_ej('FI1101', 1, 3, [ce, pi], fisica_quimica, C3),
    curso_ej('FI1201', 1, 1, [ce, pi], fisica_quimica, C4).
ejemplo(4, d_incompatibilidad, [C1, C2, C3]) :-
    curso_ej('CI1407', 1, 2, [ce], humanidades, C1),
    curso_ej('CI1106', 2, 2, [pi], humanidades, C2),
    curso_ej('MA1102', 1, 4, [ce, pi], matematica, C3).
ejemplo(5, e_orden, [C1, C2, C3]) :-
    curso_ej('QU1107', 1, 3, [pi], fisica_quimica, C1),
    curso_ej('FI2103', 1, 3, [pi], fisica_quimica, C2),
    curso_ej('QU1104', 1, 1, [pi], fisica_quimica, C3).

% esperado(?Nombre, ?Cumple, ?Razon, ?CursosAQuitar) con el orden de la politica
esperado(a_cumple, true, ninguna, []).
esperado(b_balance, false, balance_carreras, []).
esperado(c_area, false, limite_area, ['FI1201']).
esperado(d_incompatibilidad, false, incompatibilidad, ['CI1407', 'CI1106']).
esperado(e_orden, false, balance_carreras, []).

% ruta_datos(+Archivo, -Ruta): ruta absoluta de un archivo de data/
ruta_datos(Archivo, Ruta) :-
    module_property(ejemplos, file(Fuente)),
    file_directory_name(Fuente, DirTests),
    file_directory_name(DirTests, Raiz),
    atomic_list_concat([Raiz, '/data/', Archivo], Ruta).

% ruta_ejemplo(+Archivo, -Ruta): ruta absoluta de un archivo de tests/
ruta_ejemplo(Archivo, Ruta) :-
    module_property(ejemplos, file(Fuente)),
    file_directory_name(Fuente, DirTests),
    atomic_list_concat([DirTests, '/', Archivo], Ruta).

% Carga data/politica.pl en user, sin pasar por carga.pl.
politica_ejemplo :-
    ruta_datos('politica.pl', Ruta),
    consult(user:Ruta).
