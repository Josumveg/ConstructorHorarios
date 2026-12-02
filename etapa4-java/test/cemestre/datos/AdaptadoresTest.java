package cemestre.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.modelo.Catalogo;
import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.CombinacionValida;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AdaptadoresTest {

    private static final String CURSO = """
            {"cursos": [{"codigo": "CE1106", "nombre": "Paradigmas", "creditos": 3,
              "area": "computacion", "carreras": ["Ingeniería en Computadores"],
              "grupos": [{"numero_grupo": 1, "bloques": [
                {"dia": "K", "hora_inicio": 1700, "hora_fin": 1850}]}]}]}
            """;

    @TempDir
    Path carpeta;

    private Path archivo(String nombre, String contenido) throws IOException {
        return Files.writeString(carpeta.resolve(nombre), contenido, StandardCharsets.UTF_8);
    }

    private Catalogo catalogo(String json) throws Exception {
        return new AdaptadorCatalogoC(archivo("catalogo.json", json)).cargar();
    }

    private List<Combinacion> resultados(String combinacion) throws Exception {
        String json = "{\"combinaciones\": [" + combinacion + "]}";
        return new AdaptadorResultadosProlog(archivo("resultados.json", json))
                .cargar(catalogo(CURSO));
    }

    private static String combinacion(String curso, int grupo, String cumple, String razon) {
        return "{\"id\": 1, \"selecciones\": [{\"curso\": \"" + curso + "\", \"grupo\": " + grupo
                + "}], \"cumple\": " + cumple + ", \"razon\": " + razon
                + ", \"cursos_a_quitar\": []}";
    }

    private static void fallaCon(String parte, Ejecucion ejecucion) {
        ErrorDeDatos error = assertThrows(ErrorDeDatos.class, ejecucion::correr);
        assertTrue(error.getMessage().contains(parte), error.getMessage());
    }

    private interface Ejecucion {
        void correr() throws Exception;
    }

    // ---- Datos reales de las etapas anteriores ----

    @Test
    void cargaLosArchivosDelRepositorio() throws Exception {
        Catalogo catalogo = new AdaptadorCatalogoC(Path.of("data/catalogo_salida.json")).cargar();
        List<Combinacion> todas =
                new AdaptadorResultadosProlog(Path.of("data/resultados.json")).cargar(catalogo);
        assertEquals(85, catalogo.cantidad());
        assertEquals(60, todas.size());
        assertEquals(13, todas.stream().filter(Combinacion::esValida).count());
        Combinacion primera = todas.get(0);
        assertEquals("Dibujo Técnico", primera.selecciones().get(0).curso().nombre());
        assertEquals("Balance entre carreras", primera.motivo());
    }

    // ---- Adaptacion ----

    @Test
    void convierteLasHorasAMinutos() throws Exception {
        var bloque = catalogo(CURSO).curso("CE1106").orElseThrow()
                .grupo(1).orElseThrow().bloques().get(0);
        assertEquals(17 * 60, bloque.inicio());
        assertEquals(18 * 60 + 50, bloque.fin());
    }

    @Test
    void creaLaSubclaseSegunElVeredicto() throws Exception {
        assertInstanceOf(CombinacionValida.class,
                resultados(combinacion("CE1106", 1, "true", "null")).get(0));
        Combinacion rechazada =
                resultados(combinacion("CE1106", 1, "false", "\"limite_area\"")).get(0);
        assertInstanceOf(CombinacionRechazada.class, rechazada);
        assertEquals("Límite por área", rechazada.motivo());
    }

    @Test
    void sinCombinaciones() throws Exception {
        assertTrue(resultados("").isEmpty());
    }

    // ---- Errores ----

    @Test
    void archivoInexistente() {
        fallaCon("No existe",
                () -> new AdaptadorCatalogoC(carpeta.resolve("nada.json")).cargar());
    }

    @Test
    void jsonMalFormado() {
        fallaCon("no es un JSON válido", () -> catalogo("{\"cursos\": ["));
    }

    @Test
    void archivoVacio() {
        fallaCon("se esperaba un objeto", () -> catalogo(""));
    }

    @Test
    void cursoSinArea() {
        fallaCon("\"area\"", () -> catalogo(CURSO.replace("\"area\": \"computacion\",", "")));
    }

    @Test
    void tipoDeCampoInvalido() {
        fallaCon("número entero",
                () -> catalogo(CURSO.replace("\"creditos\": 3", "\"creditos\": \"tres\"")));
    }

    @Test
    void diaInvalido() {
        fallaCon("día inválido", () -> catalogo(CURSO.replace("\"K\"", "\"X\"")));
    }

    @Test
    void horaInvalida() {
        fallaCon("hora inválida", () -> catalogo(CURSO.replace("1850", "1875")));
    }

    @Test
    void cursoQueNoEstaEnElCatalogo() {
        fallaCon("no está en el catálogo",
                () -> resultados(combinacion("ZZ0000", 1, "true", "null")));
    }

    @Test
    void grupoQueNoExiste() {
        fallaCon("no tiene el grupo 9",
                () -> resultados(combinacion("CE1106", 9, "true", "null")));
    }

    @Test
    void veredictoContradictorio() {
        fallaCon("se contradicen",
                () -> resultados(combinacion("CE1106", 1, "false", "null")));
    }
}
