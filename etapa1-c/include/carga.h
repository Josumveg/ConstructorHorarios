#ifndef CARGA_H
#define CARGA_H

#include "estructuras.h"

/* Retornan EXITO o un codigo de error de constantes.h. */
int cargar_catalogo(const char *ruta, Catalogo *catalogo);

int cargar_historial(const char *ruta, Historial *historial);

void liberar_catalogo(Catalogo *catalogo);

void liberar_historial(Historial *historial);

#endif /* CARGA_H */
