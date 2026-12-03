% Pruebas de las reglas de politica.

:- use_module(library(plunit)).
:- use_module('../src/modelo').
:- use_module('../src/reglas').
:- use_module(ejemplos).

:- begin_tests(reglas, [setup(politica_ejemplo)]).

test(balance_una_sola_carrera_pasa_el_maximo, [nondet]) :-
    ejemplo(2, _, Cursos),
    viola_balance(Cursos).

test(balance_equilibrada, [fail]) :-
    ejemplo(1, _, Cursos),
    viola_balance(Cursos).

test(balance_compartidos_reparten_creditos, [fail]) :-
    ejemplo(3, _, Cursos),
    viola_balance(Cursos).

test(creditos_carrera_con_carrera_dada) :-
    ejemplo(3, _, Cursos),
    carrera(ce, Ce),
    creditos_carrera(Cursos, Ce, Creditos),
    Creditos =:= 13 rdiv 2.

test(creditos_carrera_enumera_carreras) :-
    ejemplo(3, _, Cursos),
    findall(Carrera, creditos_carrera(Cursos, Carrera, _), Carreras),
    sort(Carreras, Ordenadas),
    carrera(ce, Ce),
    carrera(pi, Pi),
    sort([Ce, Pi], Ordenadas).

test(creditos_carrera_no_repite) :-
    ejemplo(3, _, Cursos),
    findall(Carrera-Creditos, creditos_carrera(Cursos, Carrera, Creditos), Pares),
    length(Pares, 2).

test(area_con_tres_cursos, [nondet]) :-
    ejemplo(3, _, Cursos),
    viola_area(Cursos).

test(area_con_dos_cursos_pasa, [fail]) :-
    ejemplo(4, _, Cursos),
    viola_area(Cursos).

test(incompatibilidad_con_par, [nondet]) :-
    ejemplo(4, _, Cursos),
    viola_incompatibilidad(Cursos).

test(incompatibilidad_sin_par, [fail]) :-
    ejemplo(1, _, Cursos),
    viola_incompatibilidad(Cursos).

test(incompatibles_verifica_un_par, [nondet]) :-
    incompatibles('CI1407', 'CI1106').

test(incompatibles_es_simetrica, [nondet]) :-
    incompatibles('CI1106', 'CI1407').

test(incompatibles_par_no_declarado, [fail]) :-
    incompatibles('CE1106', 'MI2101').

test(incompatibles_de_un_curso, [all(X == ['CI1407'])]) :-
    incompatibles('CI1106', X).

test(incompatibles_enumera_los_pares) :-
    findall(A-B, incompatibles(A, B), Pares),
    length(Pares, 8).

test(viola_con_regla_dada) :-
    ejemplo(4, _, Cursos),
    viola(incompatibilidad, Cursos).

test(viola_enumera_las_reglas_violadas, [all(R == [balance_carreras, limite_area])]) :-
    ejemplo(5, _, Cursos),
    viola(R, Cursos).

test(viola_ninguna_regla, [fail]) :-
    ejemplo(1, _, Cursos),
    viola(_, Cursos).

% Cuatro cursos de la misma area violan la regla de varias formas.
test(viola_no_repite_reglas, [all(R == [limite_area])]) :-
    Cursos = [curso('A', 1, 3, [], x), curso('B', 1, 3, [], x),
              curso('C', 1, 3, [], x), curso('D', 1, 3, [], x)],
    viola(R, Cursos).

:- end_tests(reglas).
