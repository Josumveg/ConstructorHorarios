:- encoding(utf8).

% Politica de la etapa 3: los parametros de las reglas como hechos.

% Regla 1: porcentaje maximo de creditos por carrera.
max_porcentaje_carrera('Ingeniería en Computadores', 70).
max_porcentaje_carrera('Ingeniería en Producción Industrial', 70).

% Regla 2: maximo de cursos de una misma area en una combinacion.
max_cursos_area(2).

% Regla 3: pares incompatibles (justificacion en el README, decision 4).
par_incompatible('PI2609', 'PI2610').
par_incompatible('CI1407', 'CI1106').
par_incompatible('SE1400', 'SE1100').
par_incompatible('PI5516', 'PI3501').

% La razon de rechazo es la primera regla de esta lista que se viola.
orden_reglas([balance_carreras, limite_area, incompatibilidad]).
