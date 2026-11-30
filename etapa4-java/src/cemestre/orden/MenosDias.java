package cemestre.orden;

import cemestre.modelo.Combinacion;

/** Primero las combinaciones que obligan a ir menos dias al TEC. */
public class MenosDias implements CriterioOrden {

    @Override
    public String nombre() {
        return "Menos días en el TEC";
    }

    @Override
    public double valor(Combinacion combinacion) {
        return combinacion.horario().diasConClases();
    }

    @Override
    public String describir(Combinacion combinacion) {
        int dias = combinacion.horario().diasConClases();
        return dias == 1 ? "1 día en el TEC" : dias + " días en el TEC";
    }
}
