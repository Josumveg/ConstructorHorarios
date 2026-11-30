package cemestre.orden;

import cemestre.modelo.Combinacion;
import cemestre.modelo.Horas;

/** Hora promedio de inicio de menor a mayor. */
public class InicioMasTemprano implements CriterioOrden {

    @Override
    public String nombre() {
        return "Hora promedio de inicio";
    }

    @Override
    public double valor(Combinacion combinacion) {
        return combinacion.horario().inicioPromedio();
    }

    @Override
    public String describir(Combinacion combinacion) {
        int minutos = (int) Math.round(combinacion.horario().inicioPromedio());
        return "Inicio promedio " + Horas.reloj(minutos);
    }
}
