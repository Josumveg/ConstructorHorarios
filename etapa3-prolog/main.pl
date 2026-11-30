% Punto de entrada de la etapa 3.
%
% Uso:
%   swipl main.pl [combinaciones] [politica] [salida]

:- use_module(library(main)).
:- use_module(src/modelo).
:- use_module(src/carga).
:- use_module(src/evaluacion).
:- use_module(src/exportacion).

:- initialization(main, main).

ejecutar(RutaCombinaciones, RutaPolitica, RutaSalida) :-
    cargar_politica(RutaPolitica),
    cargar_combinaciones(RutaCombinaciones),
    evaluar_todas(Resultados),
    exportar_resultados(RutaSalida, Resultados).

% La ruta del argumento I o, si no se paso, la de data/ junto a main.pl.
ruta(Argv, I, _, Ruta) :-
    nth0(I, Argv, Ruta),
    !.
ruta(_, _, Defecto, Ruta) :-
    source_file(user:main(_), Archivo),
    file_directory_name(Archivo, Carpeta),
    directory_file_path(Carpeta, Defecto, Ruta).

main(Argv) :-
    ruta(Argv, 0, 'data/combinaciones.json', RutaCombinaciones),
    ruta(Argv, 1, 'data/politica.pl', RutaPolitica),
    ruta(Argv, 2, 'data/resultados.json', RutaSalida),
    catch(ejecutar(RutaCombinaciones, RutaPolitica, RutaSalida),
          Error,
          ( print_message(error, Error), halt(1) )),
    format("Resultados exportados a ~w~n", [RutaSalida]).
