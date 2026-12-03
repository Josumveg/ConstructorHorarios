package cemestre.explorador;

import cemestre.modelo.Combinacion;

/** Que combinaciones se muestran en la lista. */
public enum Filtro {
    TODAS("Todas"),
    VALIDAS("Válidas"),
    RECHAZADAS("Rechazadas");

    private final String nombre;

    Filtro(String nombre) {
        this.nombre = nombre;
    }

    public String nombre() {
        return nombre;
    }

    public boolean acepta(Combinacion combinacion) {
        return this == TODAS || combinacion.esValida() == (this == VALIDAS);
    }
}
