:- module(razon, [primera_violacion/2,
                  primera_violacion/3,
                  cumple/1,
                  evaluar/2]).

% Primera regla que viola una combinación, según un orden (README, 2.2.1).
%   primera_violacion(+Orden, +Cursos, -Regla), y primera_violacion/2 con
%       el orden_reglas/1 de la política.
%   cumple(+Cursos): negación por falla.
%   evaluar(+Cursos, -Veredicto): cumple, o viola(Regla).

:- use_module(modelo).
:- use_module(reglas).

% El corte impide revisar las reglas siguientes. Regla se unifica después del
% corte para que solo tenga éxito si es de verdad la primera violación.
primera_violacion([R0|_], Cursos, Regla) :-
    viola(R0, Cursos),
    !,
    Regla = R0.
primera_violacion([_|Resto], Cursos, Regla) :-
    primera_violacion(Resto, Cursos, Regla).

% Con el orden de la política.
primera_violacion(Cursos, Regla) :-
    orden_reglas(Orden),
    primera_violacion(Orden, Cursos, Regla).

% Negación por falla: cumple si no se puede demostrar ninguna violación.
cumple(Cursos) :-
    \+ primera_violacion(Cursos, _).

% El corte evita que una combinación rechazada salga también como cumple.
evaluar(Cursos, Veredicto) :-
    primera_violacion(Cursos, Regla),
    !,
    Veredicto = viola(Regla).
evaluar(_Cursos, cumple).
