package cemestre.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.Ejemplos;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModeloTest {

    @Test
    void elRecesoNoCuentaComoHueco() {
        HorarioSemanal horario = Ejemplos.compacta().horario();
        assertEquals(1, horario.diasConClases());
        assertEquals(0, horario.minutosDeHuecos());
        assertEquals(450, horario.inicioPromedio());
        assertEquals(220, horario.cargaMaximaDiaria());
    }

    @Test
    void cuentaLosHuecosEntreClases() {
        assertEquals(220, Ejemplos.conHueco().horario().minutosDeHuecos());
    }

    @Test
    void promediaElInicioDeCadaDia() {
        HorarioSemanal horario = Ejemplos.repartida().horario();
        assertEquals(2, horario.diasConClases());
        assertEquals((570 + 780) / 2.0, horario.inicioPromedio());
        assertEquals(110, horario.cargaMaximaDiaria());
    }

    @Test
    void horarioSinClases() {
        HorarioSemanal horario = new HorarioSemanal(List.of());
        assertEquals(0, horario.diasConClases());
        assertEquals(0, horario.inicioPromedio());
        assertEquals(0, horario.cargaMaximaDiaria());
    }

    @Test
    void sumaLosCreditos() {
        assertEquals(7, Ejemplos.compacta().creditos());
    }

    @Test
    void cadaSubclaseDescribeSuVeredicto() {
        Combinacion valida = Ejemplos.compacta();
        Combinacion rechazada = Ejemplos.conHueco();
        assertEquals("Cumple", valida.estado());
        assertEquals("", valida.sugerencia());
        assertEquals("Rechazada", rechazada.estado());
        assertEquals("Límite por área", rechazada.motivo());
        assertTrue(rechazada.sugerencia().contains("no es suficiente"));
    }

    @Test
    void sugiereLosCursosAQuitar() {
        Seleccion s = Ejemplos.seleccion("FI1201", 1, Ejemplos.bloque(Dia.LUNES, 7, 30));
        Combinacion c = new CombinacionRechazada(9, List.of(s),
                new Regla("balance_carreras"), List.of(s.curso()));
        assertTrue(c.sugerencia().contains("FI1201 Curso FI1201"));
    }

    @Test
    void unaReglaNuevaSeMuestraConSuNombre() {
        Regla regla = new Regla("max_cursos");
        assertEquals("max cursos", regla.titulo());
        assertTrue(regla.descripcion().contains("max_cursos"));
    }

    @Test
    void rechazaUnBloqueQueTerminaAntesDeEmpezar() {
        assertThrows(IllegalArgumentException.class, () -> new Bloque(Dia.LUNES, 600, 500));
    }

    @Test
    void reconoceLasLetrasDelCatalogo() {
        assertEquals(Dia.MARTES, Dia.desdeLetra("K").orElseThrow());
        assertEquals(Dia.MIERCOLES, Dia.desdeLetra("M").orElseThrow());
        assertTrue(Dia.desdeLetra("X").isEmpty());
    }

    @Test
    void formateaHoras() {
        assertEquals("7:05", Horas.reloj(425));
        assertEquals("45 min", Horas.duracion(45));
        assertEquals("2 h", Horas.duracion(120));
        assertEquals("1 h 40 min", Horas.duracion(100));
    }
}
