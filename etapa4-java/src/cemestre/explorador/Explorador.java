package cemestre.explorador;

import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Sujeto del Observer: guarda las combinaciones, el filtro, el criterio y la
 * seleccion. Solo conoce la interfaz ObservadorExplorador, no las vistas.
 */
public class Explorador {

    private final List<ObservadorExplorador> observadores = new ArrayList<>();
    private List<Combinacion> todas = List.of();
    private List<Combinacion> visibles = List.of();
    private Filtro filtro = Filtro.TODAS;
    private CriterioOrden criterio;
    private Combinacion seleccion;

    public Explorador(CriterioOrden criterioInicial) {
        this.criterio = criterioInicial;
    }

    public void agregarObservador(ObservadorExplorador observador) {
        observadores.add(observador);
        observador.alCambiarLista(this);
        observador.alCambiarSeleccion(this);
    }

    /** Reemplaza los datos y selecciona la primera combinacion. */
    public void cargar(List<Combinacion> combinaciones) {
        todas = List.copyOf(combinaciones);
        seleccion = null;
        actualizarLista();
    }

    public void filtrar(Filtro nuevo) {
        filtro = nuevo;
        actualizarLista();
    }

    public void ordenarPor(CriterioOrden nuevo) {
        criterio = nuevo;
        actualizarLista();
    }

    public void seleccionar(Combinacion combinacion) {
        if (combinacion == seleccion || !visibles.contains(combinacion)) {
            return;
        }
        seleccion = combinacion;
        observadores.forEach(o -> o.alCambiarSeleccion(this));
    }

    /** La seleccion se conserva si sigue visible. */
    private void actualizarLista() {
        visibles = todas.stream()
                        .filter(filtro::acepta)
                        .sorted(criterio.comparador())
                        .toList();
        if (!visibles.contains(seleccion)) {
            seleccion = visibles.isEmpty() ? null : visibles.get(0);
        }
        observadores.forEach(o -> o.alCambiarLista(this));
        observadores.forEach(o -> o.alCambiarSeleccion(this));
    }

    public List<Combinacion> todas() {
        return todas;
    }

    public List<Combinacion> visibles() {
        return visibles;
    }

    public Filtro filtro() {
        return filtro;
    }

    public CriterioOrden criterio() {
        return criterio;
    }

    public Optional<Combinacion> seleccion() {
        return Optional.ofNullable(seleccion);
    }

    public long cantidad(Filtro cual) {
        return todas.stream().filter(cual::acepta).count();
    }
}
