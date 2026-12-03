package cemestre.orden;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cemestre.Ejemplos;
import cemestre.modelo.Combinacion;
import java.util.List;
import org.junit.jupiter.api.Test;

class CriteriosTest {

    /** Los ids en el orden que da el criterio. */
    private static List<Integer> ordenar(CriterioOrden criterio) {
        return Ejemplos.todas().stream()
                .sorted(criterio.comparador())
                .map(Combinacion::id)
                .toList();
    }

    @Test
    void menosDias() {
        // 1 y 2 empatan en un dia: queda primero el menor id
        assertEquals(List.of(1, 2, 3), ordenar(new MenosDias()));
        assertEquals("2 días en el TEC", new MenosDias().describir(Ejemplos.repartida()));
    }

    @Test
    void menosHuecos() {
        assertEquals(List.of(1, 3, 2), ordenar(new MenosHuecos()));
        assertEquals("Sin huecos", new MenosHuecos().describir(Ejemplos.compacta()));
        assertEquals("3 h 40 min de huecos", new MenosHuecos().describir(Ejemplos.conHueco()));
    }

    @Test
    void inicioPromedioDeMenorAMayor() {
        assertEquals(List.of(1, 2, 3), ordenar(new InicioMasTemprano()));
        assertEquals("Inicio promedio 11:15",
                new InicioMasTemprano().describir(Ejemplos.repartida()));
    }

    @Test
    void diaMasLiviano() {
        assertEquals(List.of(3, 1, 2), ordenar(new DiaMasLiviano()));
        assertEquals("Día más cargado: 1 h 50 min",
                new DiaMasLiviano().describir(Ejemplos.repartida()));
    }
}
