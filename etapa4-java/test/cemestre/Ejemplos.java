package cemestre;

import cemestre.modelo.Bloque;
import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.CombinacionValida;
import cemestre.modelo.Curso;
import cemestre.modelo.Dia;
import cemestre.modelo.Grupo;
import cemestre.modelo.Regla;
import cemestre.modelo.Seleccion;
import java.util.List;

/**
 * Combinaciones de prueba con medidas que se calculan a mano:
 *
 *   compacta    lunes 7:30-9:20 y 9:30-11:20
 *               1 dia, 0 huecos (10 min es receso), inicio 7:30, carga 3 h 40
 *   conHueco    lunes 7:30-9:20 y 13:00-14:50
 *               1 dia, 3 h 40 de huecos, inicio 7:30, carga 3 h 40
 *   repartida   martes 9:30-11:20 y jueves 13:00-14:50
 *               2 dias, 0 huecos, inicio 11:15, carga 1 h 50
 */
public final class Ejemplos {

    private Ejemplos() {
    }

    public static Bloque bloque(Dia dia, int hora, int minuto) {
        int inicio = hora * 60 + minuto;
        return new Bloque(dia, inicio, inicio + 110);
    }

    public static Seleccion seleccion(String codigo, int creditos, Bloque... bloques) {
        Grupo grupo = new Grupo(1, List.of(bloques));
        Curso curso = new Curso(codigo, "Curso " + codigo, creditos, "computacion",
                List.of("Carrera X"), List.of(grupo));
        return new Seleccion(curso, grupo);
    }

    public static Combinacion compacta() {
        return new CombinacionValida(1, List.of(
                seleccion("A", 3, bloque(Dia.LUNES, 7, 30)),
                seleccion("B", 4, bloque(Dia.LUNES, 9, 30))));
    }

    public static Combinacion conHueco() {
        return new CombinacionRechazada(2, List.of(
                seleccion("A", 3, bloque(Dia.LUNES, 7, 30)),
                seleccion("C", 2, bloque(Dia.LUNES, 13, 0))),
                new Regla("limite_area"), List.of());
    }

    public static Combinacion repartida() {
        return new CombinacionValida(3, List.of(
                seleccion("D", 3, bloque(Dia.MARTES, 9, 30)),
                seleccion("E", 3, bloque(Dia.JUEVES, 13, 0))));
    }

    public static List<Combinacion> todas() {
        return List.of(compacta(), conHueco(), repartida());
    }
}
