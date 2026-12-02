package cemestre.datos;

import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.CombinacionValida;
import cemestre.modelo.Curso;
import cemestre.modelo.Regla;
import cemestre.modelo.Seleccion;
import java.util.List;

/**
 * Factory: decide que subclase de Combinacion crear segun el veredicto que
 * exporto Prolog.
 */
public class FabricaCombinaciones {

    /** razon es null cuando la combinacion cumple. */
    public Combinacion crear(int id, List<Seleccion> selecciones, boolean cumple,
                             String razon, List<Curso> cursosAQuitar) throws ErrorDeDatos {
        if (cumple != (razon == null)) {
            throw new ErrorDeDatos("combinación " + id + ": \"cumple\" y \"razon\" se contradicen");
        }
        if (cumple) {
            return new CombinacionValida(id, selecciones);
        }
        return new CombinacionRechazada(id, selecciones, new Regla(razon), cursosAQuitar);
    }
}
