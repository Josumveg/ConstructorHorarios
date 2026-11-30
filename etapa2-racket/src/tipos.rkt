#lang racket

;; Structs compartidos por todos los modulos. Son inmutables y se exportan con
;; contratos (ver README, decision 1). Solo tienen los campos que esta etapa
;; usa.

(provide dia/c hora/c
         (contract-out
          (struct bloque ([dia dia/c] [inicio hora/c] [fin hora/c]))
          (struct grupo ([numero exact-positive-integer?]
                         [bloques (listof bloque?)]))
          (struct curso ([codigo string?]
                         [creditos exact-nonnegative-integer?]
                         [carreras (listof string?)]
                         [area string?]
                         [grupos (listof grupo?)]
                         [matriculable boolean?]))
          (struct catalogo ([cursos (listof curso?)]))
          (struct interes ([codigo string?]
                           [grupos (listof exact-positive-integer?)]))
          (struct preferencias ([intereses (listof interes?)]
                                [creditos-min exact-nonnegative-integer?]
                                [creditos-max exact-nonnegative-integer?]))
          (struct opcion ([curso curso?] [grupos (listof grupo?)]))
          (struct seleccion ([curso curso?] [grupo grupo?]))
          (struct combinacion ([selecciones (listof seleccion?)]
                               [creditos-totales exact-nonnegative-integer?]))))

;; 'L lunes, 'K martes, 'M miercoles, 'J jueves, 'V viernes, 'S sabado.
;; Misma convencion que BloqueHorario.dia en la etapa 1 (K = martes porque
;; M ya es miercoles).
(define dia/c (or/c 'L 'K 'M 'J 'V 'S))

;; Hora en formato HHMM como entero (730 = 7:30, 1500 = 15:00), igual que
;; en la etapa 1: comparar con < / > respeta el orden cronologico.
(define hora/c (integer-in 0 2359))

;; Una franja horaria de un grupo. Intervalo semiabierto [inicio, fin).
(struct bloque (dia inicio fin) #:transparent)

;; Un grupo de un curso. Puede tener varios bloques (ej. martes y jueves).
(struct grupo (numero bloques) #:transparent)

;; Un curso del catalogo. `area` solo se propaga para la etapa 3 y
;; `matriculable` ya viene calculado por la etapa 1.
(struct curso (codigo creditos carreras area grupos matriculable) #:transparent)

(struct catalogo (cursos) #:transparent)

;; Una linea de la lista de interes del estudiante: un curso y los grupos
;; que le interesan.
(struct interes (codigo grupos) #:transparent)

(struct preferencias (intereses creditos-min creditos-max) #:transparent)

;; Un curso candidato a entrar en una combinacion, ya reducido a los
;; grupos entre los que se puede elegir. Lo produce candidatos.rkt y lo
;; consume generacion.rkt.
(struct opcion (curso grupos) #:transparent)

;; Un par curso-grupo elegido. Guarda los structs completos (no solo el
;; codigo y el numero) para que la generacion pueda revisar choques
;; y la exportacion pueda escribir creditos, carreras y bloques sin volver
;; a buscar en el catalogo.
(struct seleccion (curso grupo) #:transparent)

;; Una combinacion de horario: los pares elegidos y su total de creditos.
(struct combinacion (selecciones creditos-totales) #:transparent)
