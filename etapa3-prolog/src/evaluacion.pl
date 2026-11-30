:- module(evaluacion, [evaluar_combinacion/2,
                       evaluar_todas/1]).

% Arma un resultado/5 (modelo.pl) por cada combinacion cargada.

:- use_module(modelo).
:- use_module(razon).
:- use_module(sugerencia).

evaluar_combinacion(combinacion(Id, Cursos),
                    resultado(Id, Cursos, Cumple, Razon, CursosAQuitar)) :-
    evaluar(Cursos, Veredicto),
    (   Veredicto = cumple
    ->  Cumple = true,
        Razon = ninguna,
        CursosAQuitar = []
    ;   Veredicto = viola(Razon),
        Cumple = false,
        cursos_a_quitar(Cursos, CursosAQuitar)
    ).

% Recorre por backtracking las combinaciones cargadas.
evaluar_todas(Resultados) :-
    findall(Resultado,
            ( combinacion(Id, Cursos),
              evaluar_combinacion(combinacion(Id, Cursos), Resultado)
            ),
            Resultados).
