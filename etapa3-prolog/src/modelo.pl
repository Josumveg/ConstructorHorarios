:- module(modelo, [combinacion/2,
                   curso_codigo/2,
                   curso_grupo/2,
                   curso_creditos/2,
                   curso_carreras/2,
                   curso_area/2,
                   creditos_totales/2]).

% Terminos que comparten todos los modulos:
%
%   curso(Codigo, Grupo, Creditos, Carreras, Area)
%       Carreras es una lista: una carrera, o las dos si es compartido.
%   combinacion(Id, Cursos)
%       Id es la posicion en el archivo de Racket. Solo carga.pl crea estos
%       hechos.
%   resultado(Id, Cursos, Cumple, Razon, CursosAQuitar)
%       Cumple es true o false; Razon es ninguna o la primera regla violada.

:- dynamic combinacion/2.

curso_codigo(curso(Codigo, _, _, _, _), Codigo).
curso_grupo(curso(_, Grupo, _, _, _), Grupo).
curso_creditos(curso(_, _, Creditos, _, _), Creditos).
curso_carreras(curso(_, _, _, Carreras, _), Carreras).
curso_area(curso(_, _, _, _, Area), Area).

creditos_totales([], 0).
creditos_totales([curso(_, _, Creditos, _, _)|Resto], Total) :-
    creditos_totales(Resto, Parcial),
    Total is Parcial + Creditos.
