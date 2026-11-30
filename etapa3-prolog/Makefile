# Requiere SWI-Prolog con `swipl` en el PATH. Correr desde esta carpeta.
#   make       -> carga los modulos (revisa la sintaxis)
#   make run   -> ejecuta con los archivos de data/
#   make test  -> corre todas las suites de tests/

SWIPL = swipl

.PHONY: all run test

all:
	$(SWIPL) -q -g "consult('src/modelo'),consult('src/carga'),consult('src/reglas'),consult('src/razon'),consult('src/sugerencia'),consult('src/evaluacion'),consult('src/exportacion')" -t halt

run:
	$(SWIPL) main.pl

test:
	@estado=0; for t in tests/test_*.pl; do \
	  echo "== $$t"; \
	  $(SWIPL) -q -g run_tests -t halt $$t || estado=1; \
	done; exit $$estado
