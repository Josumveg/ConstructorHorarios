package cemestre.explorador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.Ejemplos;
import cemestre.modelo.Combinacion;
import cemestre.orden.MenosDias;
import cemestre.orden.MenosHuecos;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExploradorTest {

    /** Observador de prueba: anota lo que le avisan, como una vista. */
    private static class Registro implements ObservadorExplorador {
        final List<String> avisos = new ArrayList<>();

        @Override
        public void alCambiarLista(Explorador e) {
            avisos.add("lista " + e.visibles().stream().map(Combinacion::id).toList());
        }

        @Override
        public void alCambiarSeleccion(Explorador e) {
            avisos.add("seleccion " + e.seleccion().map(Combinacion::id).orElse(0));
        }
    }

    private final Explorador explorador = new Explorador(new MenosDias());
    private final List<Combinacion> datos = Ejemplos.todas();
    private final Registro horario = new Registro();
    private final Registro resumen = new Registro();

    @BeforeEach
    void preparar() {
        explorador.cargar(datos);
        explorador.agregarObservador(horario);
        explorador.agregarObservador(resumen);
        horario.avisos.clear();
        resumen.avisos.clear();
    }

    @Test
    void cargarSeleccionaLaPrimera() {
        assertEquals(1, explorador.seleccion().orElseThrow().id());
    }

    @Test
    void lasDosVistasSeEnteranDeLaSeleccion() {
        explorador.seleccionar(datos.get(2));
        assertEquals(List.of("seleccion 3"), horario.avisos);
        assertEquals(horario.avisos, resumen.avisos);
    }

    @Test
    void cambiarElCriterioReordenaYConservaLaSeleccion() {
        explorador.seleccionar(datos.get(1));
        horario.avisos.clear();
        explorador.ordenarPor(new MenosHuecos());
        assertEquals(List.of("lista [1, 3, 2]", "seleccion 2"), horario.avisos);
    }

    @Test
    void filtrarCambiaLaSeleccionSiDejaDeVerse() {
        explorador.filtrar(Filtro.RECHAZADAS);
        assertEquals(2, explorador.seleccion().orElseThrow().id());
        explorador.filtrar(Filtro.VALIDAS);
        assertEquals(1, explorador.seleccion().orElseThrow().id());
        assertEquals(2, explorador.visibles().size());
    }

    @Test
    void cuentaPorFiltro() {
        assertEquals(3, explorador.cantidad(Filtro.TODAS));
        assertEquals(2, explorador.cantidad(Filtro.VALIDAS));
        assertEquals(1, explorador.cantidad(Filtro.RECHAZADAS));
    }

    @Test
    void ignoraSeleccionarLoQueNoSeVe() {
        explorador.filtrar(Filtro.VALIDAS);
        horario.avisos.clear();
        explorador.seleccionar(datos.get(1));
        explorador.seleccionar(null);
        assertTrue(horario.avisos.isEmpty());
    }

    @Test
    void sinCombinacionesNoHaySeleccion() {
        explorador.cargar(List.of());
        assertTrue(explorador.seleccion().isEmpty());
        assertEquals(List.of("lista []", "seleccion 0"), horario.avisos);
    }
}
