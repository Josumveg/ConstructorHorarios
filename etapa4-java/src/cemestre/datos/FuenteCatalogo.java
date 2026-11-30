package cemestre.datos;

import cemestre.modelo.Catalogo;

/** De donde sale el catalogo de cursos. */
public interface FuenteCatalogo {

    Catalogo cargar() throws ErrorDeDatos;
}
