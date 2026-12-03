package cemestre.modelo;

import java.util.List;
import java.util.stream.Collectors;

/** Combinacion que viola una regla, con los cursos que podrian quitarse. */
public class CombinacionRechazada extends Combinacion {

    private final Regla regla;
    private final List<Curso> cursosAQuitar;

    public CombinacionRechazada(int id, List<Seleccion> selecciones, Regla regla,
                                List<Curso> cursosAQuitar) {
        super(id, selecciones);
        this.regla = regla;
        this.cursosAQuitar = List.copyOf(cursosAQuitar);
    }

    @Override
    public boolean esValida() {
        return false;
    }

    @Override
    public String estado() {
        return "Rechazada";
    }

    @Override
    public String motivo() {
        return regla.titulo();
    }

    @Override
    public String explicacion() {
        return regla.descripcion();
    }

    @Override
    public String sugerencia() {
        if (cursosAQuitar.isEmpty()) {
            return "Quitar un solo curso no es suficiente para que cumpla.";
        }
        String cursos = cursosAQuitar.stream()
                .map(c -> "• " + c.codigo() + " " + c.nombre())
                .collect(Collectors.joining("\n"));
        return "Cumpliría quitando uno de estos cursos:\n" + cursos;
    }
}
