package cemestre.modelo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Las clases de una combinacion ordenadas por dia y hora, con las medidas que
 * usan los criterios de orden. No revisa choques: eso lo hizo la etapa 2.
 */
public class HorarioSemanal {

    /** Un receso de hasta 10 minutos entre clases no cuenta como hueco. */
    private static final int RECESO = 10;

    /** Una clase colocada en el horario. */
    public record Clase(Seleccion seleccion, Bloque bloque) {
    }

    private final Map<Dia, List<Clase>> porDia = new EnumMap<>(Dia.class);

    public HorarioSemanal(List<Seleccion> selecciones) {
        for (Seleccion seleccion : selecciones) {
            for (Bloque bloque : seleccion.grupo().bloques()) {
                porDia.computeIfAbsent(bloque.dia(), dia -> new ArrayList<>())
                      .add(new Clase(seleccion, bloque));
            }
        }
        for (List<Clase> clases : porDia.values()) {
            clases.sort(Comparator.comparingInt(clase -> clase.bloque().inicio()));
        }
    }

    public List<Clase> clases() {
        return porDia.values().stream().flatMap(List::stream).toList();
    }

    public int diasConClases() {
        return porDia.size();
    }

    /** Minutos libres entre la primera y la ultima clase de cada dia. */
    public int minutosDeHuecos() {
        int total = 0;
        for (List<Clase> clases : porDia.values()) {
            int fin = clases.get(0).bloque().fin();
            for (Clase clase : clases) {
                int libre = clase.bloque().inicio() - fin;
                if (libre > RECESO) {
                    total += libre;
                }
                fin = Math.max(fin, clase.bloque().fin());
            }
        }
        return total;
    }

    /** Promedio, en minutos, de la hora a la que empieza cada dia. */
    public double inicioPromedio() {
        return porDia.values().stream()
                     .mapToInt(clases -> clases.get(0).bloque().inicio())
                     .average()
                     .orElse(0);
    }

    /** Minutos de clase del dia mas cargado. */
    public int cargaMaximaDiaria() {
        return porDia.values().stream()
                     .mapToInt(clases -> clases.stream()
                                               .mapToInt(clase -> clase.bloque().duracion())
                                               .sum())
                     .max()
                     .orElse(0);
    }
}
