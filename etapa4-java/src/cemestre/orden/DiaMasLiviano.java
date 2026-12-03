package cemestre.orden;

import cemestre.modelo.Combinacion;
import cemestre.modelo.Horas;

/**
 * Criterio del grupo: primero las combinaciones cuyo dia mas cargado tiene
 * menos horas de clase, para repartir la carga en la semana.
 */
public class DiaMasLiviano implements CriterioOrden {

    @Override
    public String nombre() {
        return "Carga diaria más liviana";
    }

    @Override
    public double valor(Combinacion combinacion) {
        return combinacion.horario().cargaMaximaDiaria();
    }

    @Override
    public String describir(Combinacion combinacion) {
        return "Día más cargado: " + Horas.duracion(combinacion.horario().cargaMaximaDiaria());
    }
}
