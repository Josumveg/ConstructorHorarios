# Requiere un JDK 17 o superior con `java` y `javac` en el PATH. En Windows
# correr desde Git Bash, igual que las etapas anteriores.
#   make        -> compila bin/cemestre.jar
#   make run    -> abre la interfaz con los archivos de data/
#   make test   -> corre las pruebas (JUnit)
#   make clean  -> borra build/ y bin/

JAVA = java
JAVAC = javac
# jar se invoca con java para no depender de que este en el PATH
JAR = $(JAVA) -m jdk.jartool/sun.tools.jar.Main

ifeq ($(OS),Windows_NT)
SEP = ;
else
SEP = :
endif

FLATLAF = lib/flatlaf-3.6.2.jar
GSON = lib/gson-2.10.1.jar
JUNIT = lib/junit-platform-console-standalone-1.11.4.jar
FUENTES = $(shell find src -name '*.java')
PRUEBAS = $(shell find test -name '*.java')
PROGRAMA = bin/cemestre.jar

.PHONY: all run test clean

all: $(PROGRAMA)

# Las librerias se desempaquetan dentro del jar para que baste con java -jar
$(PROGRAMA): $(FUENTES)
	rm -rf build/clases
	mkdir -p build/clases bin
	$(JAVAC) --release 17 -encoding UTF-8 -Xlint:all -cp "$(FLATLAF)$(SEP)$(GSON)" -d build/clases $(FUENTES)
	cd build/clases && $(JAR) --extract --file ../../$(FLATLAF) && $(JAR) --extract --file ../../$(GSON)
	rm -f build/clases/META-INF/MANIFEST.MF build/clases/module-info.class build/clases/META-INF/versions/9/module-info.class
	echo "Multi-Release: true" > build/manifiesto.txt
	$(JAR) --create --file $(PROGRAMA) --main-class cemestre.Main --manifest build/manifiesto.txt -C build/clases .

run: all
	$(JAVA) -jar $(PROGRAMA)

test: all
	rm -rf build/pruebas
	mkdir -p build/pruebas
	$(JAVAC) --release 17 -encoding UTF-8 -cp "$(PROGRAMA)$(SEP)$(JUNIT)" -d build/pruebas $(PRUEBAS)
	$(JAVA) -jar $(JUNIT) execute --disable-banner --disable-ansi-colors --details=tree --class-path "$(PROGRAMA)$(SEP)build/pruebas" --scan-class-path build/pruebas

clean:
	rm -rf build bin
