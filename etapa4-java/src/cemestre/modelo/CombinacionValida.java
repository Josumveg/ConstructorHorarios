package cemestre.modelo;

import java.util.List;

/** Combinacion que cumple todas las reglas de politica. */
public class CombinacionValida extends Combinacion {

    public CombinacionValida(int id, List<Seleccion> selecciones) {
        super(id, selecciones);
    }

    @Override
    public boolean esValida() {
        return true;
    }

    @Override
    public String estado() {
        return "Cumple";
    }

    @Override
    public String motivo() {
        return "Cumple todas las reglas";
    }

    @Override
    public String explicacion() {
        return "Se puede matricular según la política académica.";
    }

    @Override
    public String sugerencia() {
        return "";
    }
}
