package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

/**
 * Strategy: una forma de ordenar las combinaciones. En todos los criterios un
 * valor menor es mejor; los empates quedan en el orden de Racket.
 */
public interface CriterioOrden {

    String nombre();

    double valor(Combinacion combinacion);

    /** El valor de la combinacion en palabras, para mostrarlo. */
    String describir(Combinacion combinacion);

    default Comparator<Combinacion> comparador() {
        return Comparator.<Combinacion>comparingDouble(this::valor)
                         .thenComparingInt(Combinacion::id);
    }
}
