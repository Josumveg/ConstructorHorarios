package cemestre.datos;

import cemestre.modelo.Catalogo;
import cemestre.modelo.Combinacion;
import java.util.List;

/** De donde salen las combinaciones evaluadas. */
public interface FuenteCombinaciones {

    /** Cada curso y grupo se busca en el catalogo dado. */
    List<Combinacion> cargar(Catalogo catalogo) throws ErrorDeDatos;
}
