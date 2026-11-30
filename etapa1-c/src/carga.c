#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "cJSON.h"
#include "../include/carga.h"

/* Carga del catalogo y del historial desde JSON con cJSON. El esquema esta
 * en data/data_doc.md. */

/* Lee el archivo completo a un buffer que se libera con free(). Retorna NULL
 * si no existe, esta vacio o supera MAX_TAMANO_JSON. Se abre en modo binario
 * para que el tamano de ftell() coincida con lo leido en Windows. */
static char *leer_archivo_completo(const char *ruta) {
    FILE *archivo = fopen(ruta, "rb");
    if (archivo == NULL) {
        return NULL;
    }

    fseek(archivo, 0, SEEK_END);
    long tamano = ftell(archivo);
    rewind(archivo);

    if (tamano <= 0 || tamano > MAX_TAMANO_JSON) {
        fclose(archivo);
        return NULL;
    }

    char *buffer = malloc((size_t)tamano + 1);
    if (buffer == NULL) {
        fclose(archivo);
        return NULL;
    }

    size_t leidos = fread(buffer, 1, (size_t)tamano, archivo);
    fclose(archivo);

    buffer[leidos] = '\0';
    return buffer;
}

/* strncpy que siempre termina en '\0'. */
static void copiar_seguro(char *destino, const char *origen, size_t tamano_destino) {
    strncpy(destino, origen, tamano_destino - 1);
    destino[tamano_destino - 1] = '\0';
}

/* Copia una lista de codigos de curso. Si el arreglo no existe queda vacia. */
static void cargar_lista_codigos(const cJSON *array_json, char destino[][MAX_LONG_CODIGO], int limite, int *cantidad) {
    const cJSON *item = NULL;

    *cantidad = 0;
    cJSON_ArrayForEach(item, array_json) {
        if (*cantidad >= limite) {
            break;
        }
        if (cJSON_IsString(item)) {
            copiar_seguro(destino[*cantidad], item->valuestring, MAX_LONG_CODIGO);
            (*cantidad)++;
        }
    }
}

/* Llena 'curso' a partir de un objeto JSON del arreglo "cursos". Retorna
 * EXITO o ERROR_FORMATO si le faltan los campos obligatorios (codigo,
 * nombre, creditos, area). */
static int cargar_curso(const cJSON *curso_json, Curso *curso) {
    const cJSON *codigo = cJSON_GetObjectItemCaseSensitive(curso_json, "codigo");
    const cJSON *nombre = cJSON_GetObjectItemCaseSensitive(curso_json, "nombre");
    const cJSON *creditos = cJSON_GetObjectItemCaseSensitive(curso_json, "creditos");
    const cJSON *area = cJSON_GetObjectItemCaseSensitive(curso_json, "area");

    if (!cJSON_IsString(codigo) || !cJSON_IsString(nombre) || !cJSON_IsNumber(creditos)
        || !cJSON_IsString(area)) {
        return ERROR_FORMATO;
    }

    copiar_seguro(curso->codigo, codigo->valuestring, MAX_LONG_CODIGO);
    copiar_seguro(curso->nombre, nombre->valuestring, MAX_LONG_NOMBRE);
    curso->creditos = creditos->valueint;
    copiar_seguro(curso->area, area->valuestring, MAX_LONG_AREA);

    /* Los calculan despues los modulos de choques y requisitos. */
    curso->choca_con_otro = 0;
    curso->matriculable = 0;

    curso->cantidad_carreras = 0;
    const cJSON *carreras_json = cJSON_GetObjectItemCaseSensitive(curso_json, "carreras");
    const cJSON *carrera_item = NULL;
    cJSON_ArrayForEach(carrera_item, carreras_json) {
        if (curso->cantidad_carreras >= MAX_CARRERAS) {
            break;
        }
        if (cJSON_IsString(carrera_item)) {
            copiar_seguro(curso->carreras[curso->cantidad_carreras], carrera_item->valuestring, MAX_LONG_NOMBRE_CARRERA);
            curso->cantidad_carreras++;
        }
    }

    cargar_lista_codigos(cJSON_GetObjectItemCaseSensitive(curso_json, "requisitos"),
                          curso->requisitos, MAX_REQ, &curso->cantidad_requisitos);
    cargar_lista_codigos(cJSON_GetObjectItemCaseSensitive(curso_json, "correquisitos"),
                          curso->correquisitos, MAX_REQ, &curso->cantidad_correquisitos);

    curso->cantidad_grupos = 0;
    const cJSON *grupos_json = cJSON_GetObjectItemCaseSensitive(curso_json, "grupos");
    const cJSON *grupo_json = NULL;
    cJSON_ArrayForEach(grupo_json, grupos_json) {
        if (curso->cantidad_grupos >= MAX_GRUPOS) {
            break;
        }
        Grupo *grupo = &curso->grupos[curso->cantidad_grupos];

        const cJSON *numero_grupo = cJSON_GetObjectItemCaseSensitive(grupo_json, "numero_grupo");
        grupo->numero_grupo = cJSON_IsNumber(numero_grupo) ? numero_grupo->valueint : 0;

        grupo->cantidad_bloques = 0;
        const cJSON *bloques_json = cJSON_GetObjectItemCaseSensitive(grupo_json, "bloques");
        const cJSON *bloque_json = NULL;
        cJSON_ArrayForEach(bloque_json, bloques_json) {
            if (grupo->cantidad_bloques >= MAX_BLOQUES) {
                break;
            }
            BloqueHorario *bloque = &grupo->bloques[grupo->cantidad_bloques];

            const cJSON *dia = cJSON_GetObjectItemCaseSensitive(bloque_json, "dia");
            const cJSON *hora_inicio = cJSON_GetObjectItemCaseSensitive(bloque_json, "hora_inicio");
            const cJSON *hora_fin = cJSON_GetObjectItemCaseSensitive(bloque_json, "hora_fin");

            /* En el JSON el dia es un string de un caracter. */
            bloque->dia = (cJSON_IsString(dia) && dia->valuestring[0] != '\0') ? dia->valuestring[0] : '\0';
            bloque->hora_inicio = cJSON_IsNumber(hora_inicio) ? hora_inicio->valueint : 0;
            bloque->hora_fin = cJSON_IsNumber(hora_fin) ? hora_fin->valueint : 0;

            grupo->cantidad_bloques++;
        }

        curso->cantidad_grupos++;
    }

    return EXITO;
}

int cargar_catalogo(const char *ruta, Catalogo *catalogo) {
    if (ruta == NULL || catalogo == NULL) {
        return ERROR_ARCHIVO;
    }
    catalogo->cantidad_cursos = 0;

    char *texto = leer_archivo_completo(ruta);
    if (texto == NULL) {
        return ERROR_ARCHIVO;
    }

    cJSON *raiz = cJSON_Parse(texto);
    free(texto);
    if (raiz == NULL) {
        return ERROR_FORMATO;
    }

    const cJSON *cursos_json = cJSON_GetObjectItemCaseSensitive(raiz, "cursos");
    if (!cJSON_IsArray(cursos_json)) {
        cJSON_Delete(raiz);
        return ERROR_FORMATO;
    }

    const cJSON *curso_json = NULL;
    cJSON_ArrayForEach(curso_json, cursos_json) {
        if (catalogo->cantidad_cursos >= MAX_CURSOS) {
            cJSON_Delete(raiz);
            return ERROR_MEMORIA;
        }

        int resultado = cargar_curso(curso_json, &catalogo->cursos[catalogo->cantidad_cursos]);
        if (resultado != EXITO) {
            cJSON_Delete(raiz);
            return resultado;
        }
        catalogo->cantidad_cursos++;
    }

    cJSON_Delete(raiz);
    return EXITO;
}

int cargar_historial(const char *ruta, Historial *historial) {
    if (ruta == NULL || historial == NULL) {
        return ERROR_ARCHIVO;
    }
    historial->cantidad_aprobados = 0;

    char *texto = leer_archivo_completo(ruta);
    if (texto == NULL) {
        return ERROR_ARCHIVO;
    }

    cJSON *raiz = cJSON_Parse(texto);
    free(texto);
    if (raiz == NULL) {
        return ERROR_FORMATO;
    }

    const cJSON *aprobados_json = cJSON_GetObjectItemCaseSensitive(raiz, "aprobados");
    if (!cJSON_IsArray(aprobados_json)) {
        cJSON_Delete(raiz);
        return ERROR_FORMATO;
    }

    cargar_lista_codigos(aprobados_json, historial->aprobados, MAX_CURSOS, &historial->cantidad_aprobados);

    cJSON_Delete(raiz);
    return EXITO;
}

void liberar_catalogo(Catalogo *catalogo) {
    if (catalogo == NULL) {
        return;
    }
    /* Solo hay arreglos estaticos: basta con reiniciar el contador. */
    catalogo->cantidad_cursos = 0;
}

void liberar_historial(Historial *historial) {
    if (historial == NULL) {
        return;
    }
    historial->cantidad_aprobados = 0;
}
