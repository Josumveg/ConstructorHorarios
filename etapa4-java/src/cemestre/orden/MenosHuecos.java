package cemestre.orden;

import cemestre.modelo.Combinacion;
import cemestre.modelo.Horas;

/** Primero las combinaciones con menos tiempo muerto entre clases. */
public class MenosHuecos implements CriterioOrden {

    @Override
    public String nombre() {
        return "Menos huecos";
    }

    @Override
    public double valor(Combinacion combinacion) {
        return combinacion.horario().minutosDeHuecos();
    }

    @Override
    public String describir(Combinacion combinacion) {
        int minutos = combinacion.horario().minutosDeHuecos();
        return minutos == 0 ? "Sin huecos" : Horas.duracion(minutos) + " de huecos";
    }
}
