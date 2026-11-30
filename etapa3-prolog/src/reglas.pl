:- module(reglas, [viola/2,
                   viola_balance/1,
                   viola_area/1,
                   viola_incompatibilidad/1,
                   creditos_carrera/3,
                   incompatibles/2]).

% Las tres reglas, parametrizadas por los hechos de data/politica.pl. Cada
% viola_* tiene exito cuando la combinacion VIOLA la regla.
%   balance_carreras: un curso compartido reparte sus creditos en partes
%       iguales (README, decision 3). Se compara sin dividir y con rdiv.
%   limite_area: mas de max_cursos_area(N) cursos de una misma area.
%   incompatibilidad: los dos cursos de un par declarado incompatible.

:- use_module(modelo).

% viola(?Regla, +Cursos): con once/1 cada regla violada sale una sola vez.
viola(balance_carreras, Cursos) :- once(viola_balance(Cursos)).
viola(limite_area, Cursos) :- once(viola_area(Cursos)).
viola(incompatibilidad, Cursos) :- once(viola_incompatibilidad(Cursos)).

% Alguna carrera pasa su porcentaje maximo.
viola_balance(Cursos) :-
    creditos_totales(Cursos, Total),
    max_porcentaje_carrera(Carrera, Maximo),
    creditos_carrera(Cursos, Carrera, CreditosCarrera),
    CreditosCarrera * 100 > Maximo * Total.

% contar_area(+Cursos, +Area, -Cantidad)
contar_area([], _, 0).

contar_area([Cabeza|Resto], Area, Cantidad) :-
    curso_area(Cabeza, Area),
    contar_area(Resto, Area, Subtotal),
    Cantidad is Subtotal + 1.

contar_area([Cabeza|Resto], Area, Cantidad) :-
    curso_area(Cabeza, AreaCurso),
    AreaCurso \= Area,
    contar_area(Resto, Area, Cantidad).

viola_area(Cursos) :-
    Cursos = [Cabeza|_],
    curso_area(Cabeza, Area),
    max_cursos_area(N),
    contar_area(Cursos, Area, Cantidad),
    Cantidad > N.

viola_area([_|Resto]) :-
    viola_area(Resto).

% La combinacion trae los dos cursos de un par incompatible.
viola_incompatibilidad(Cursos) :-
    Cursos=[Cabeza|Resto],
    member(OtroCurso, Resto),
    curso_codigo(Cabeza, Codigo1),
    curso_codigo(OtroCurso, Codigo2),
    incompatibles(Codigo1, Codigo2).

viola_incompatibilidad([_|Resto]) :-
    viola_incompatibilidad(Resto).

% creditos_carrera(+Cursos, ?Carrera, ?Creditos)
% Sin carrera enumera cada una de la combinacion una sola vez.
creditos_carrera(Cursos, Carrera, Creditos) :-
    var(Carrera),
    !,
    findall(C, (member(Curso, Cursos), curso_carreras(Curso, Cs), member(C, Cs)), Todas),
    sort(Todas, Unicas),
    member(Carrera, Unicas),
    sumar_carrera(Cursos, Carrera, Creditos).
creditos_carrera(Cursos, Carrera, Creditos) :-
    sumar_carrera(Cursos, Carrera, Creditos).

sumar_carrera([], _, 0).
sumar_carrera([Curso|Resto], Carrera, Creditos) :-
    curso_carreras(Curso, Carreras),
    curso_creditos(Curso, CreditosCurso),
    sumar_carrera(Resto, Carrera, Subtotal),
    (   memberchk(Carrera, Carreras)
    ->  length(Carreras, N),
        Creditos is Subtotal + CreditosCurso rdiv N
    ;   Creditos = Subtotal
    ).

% incompatibles(?A, ?B)
incompatibles(A, B) :-
    par_incompatible(X,Y),
    X=A,
    Y=B.
incompatibles(A, B) :-
    par_incompatible(X,Y),
    X=B,
    Y=A.
