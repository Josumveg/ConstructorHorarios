package cemestre.modelo;

import java.util.List;

/**
 * Una combinacion evaluada por Prolog. Las subclases dicen como se presenta el
 * veredicto, asi la interfaz no pregunta de que tipo es cada una.
 */
public abstract class Combinacion {

    private final int id;
    private final List<Seleccion> selecciones;
    private final HorarioSemanal horario;

    protected Combinacion(int id, List<Seleccion> selecciones) {
        this.id = id;
        this.selecciones = List.copyOf(selecciones);
        this.horario = new HorarioSemanal(this.selecciones);
    }

    public int id() {
        return id;
    }

    public List<Seleccion> selecciones() {
        return selecciones;
    }

    public HorarioSemanal horario() {
        return horario;
    }

    public int creditos() {
        return selecciones.stream().mapToInt(s -> s.curso().creditos()).sum();
    }

    public abstract boolean esValida();

    /** Etiqueta corta del veredicto. */
    public abstract String estado();

    /** Titulo del motivo del veredicto. */
    public abstract String motivo();

    /** Explicacion para el estudiante. */
    public abstract String explicacion();

    /** Que hacer para que cumpla. Vacio si no hay nada que sugerir. */
    public abstract String sugerencia();
}
