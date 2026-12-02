package cemestre.explorador;

/** Observer: lo implementa quien necesite enterarse de los cambios. */
public interface ObservadorExplorador {

    /** Cambiaron los datos, el filtro o el criterio de orden. */
    void alCambiarLista(Explorador explorador);

    void alCambiarSeleccion(Explorador explorador);
}
