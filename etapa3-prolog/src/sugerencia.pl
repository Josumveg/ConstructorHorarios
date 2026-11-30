:- module(sugerencia, [cursos_a_quitar/2]).

% Criterio de grupos de 4: cursos que, quitados de uno en uno, dejan la
% combinación cumpliendo todas las reglas. Reutiliza cumple/1 (README,
% decisión 7).

:- use_module(modelo).
:- use_module(razon).

% Si ya cumple no hay nada que quitar.
cursos_a_quitar(Cursos, Codigos) :-
    cumple(Cursos),
    !,
    Codigos = [].
% Quita un curso a la vez y junta los que dejan una combinación válida y no
% vacía.
cursos_a_quitar(Cursos, Codigos) :-
    findall(Codigo,
            ( select(Curso, Cursos, Resto),
              Resto \== [],
              cumple(Resto),
              curso_codigo(Curso, Codigo) ),
            Codigos).
