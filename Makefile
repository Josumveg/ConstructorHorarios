# Corre las 4 etapas en orden: cada una lee lo que escribio la anterior.
# Requiere gcc, racket, swipl y un JDK 17+. En Windows correr desde Git Bash.
#
#   make todo    -> corre las 4 etapas y abre la interfaz
#   make datos   -> solo genera los archivos en build/pipeline/
#   make test    -> pruebas de las 4 etapas
#
# Los archivos de entrada se pueden cambiar sin tocar el codigo:
#   make todo PREFERENCIAS=otras.json POLITICA=otra.pl HISTORIAL=otro.json

CATALOGO = etapa1-c/data/catalogo.json
HISTORIAL = etapa1-c/data/historial.json
PREFERENCIAS = etapa2-racket/data/preferencias.json
POLITICA = etapa3-prolog/data/politica.pl
SALIDA = build/pipeline

JAVA = java
RACKET = racket
# En Windows el instalador de SWI-Prolog no siempre lo deja en el PATH
SWIPL = $(shell command -v swipl || echo "/c/Program Files/swipl/bin/swipl.exe")

.PHONY: todo datos test

todo: datos
	$(MAKE) -C etapa4-java
	$(JAVA) -jar etapa4-java/bin/cemestre.jar $(SALIDA)/resultados.json $(SALIDA)/catalogo_salida.json

datos:
	mkdir -p $(SALIDA)
	$(MAKE) -C etapa1-c
	etapa1-c/bin/cemestre $(CATALOGO) $(HISTORIAL) $(SALIDA)/catalogo_salida.json
	$(RACKET) etapa2-racket/main.rkt $(SALIDA)/catalogo_salida.json $(PREFERENCIAS) $(SALIDA)/combinaciones.json
	"$(SWIPL)" etapa3-prolog/main.pl $(SALIDA)/combinaciones.json $(POLITICA) $(SALIDA)/resultados.json

test:
	cd etapa1-c && mkdir -p build && for t in tests/*/*.c; do \
	  gcc -std=c11 -Iinclude -Ilib/cjson $$t $$(ls src/*.c lib/cjson/cJSON.c | grep -v main.c) -o build/prueba && ./build/prueba || exit 1; \
	done
	$(MAKE) -C etapa2-racket test
	$(MAKE) -C etapa3-prolog test SWIPL='"$(SWIPL)"'
	$(MAKE) -C etapa4-java test
