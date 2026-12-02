package cemestre.modelo;

import java.util.Optional;

/** Dia de clases con la letra que usa el catalogo (K es martes). */
public enum Dia {
    LUNES("L", "Lunes"),
    MARTES("K", "Martes"),
    MIERCOLES("M", "Miércoles"),
    JUEVES("J", "Jueves"),
    VIERNES("V", "Viernes"),
    SABADO("S", "Sábado");

    private final String letra;
    private final String nombre;

    Dia(String letra, String nombre) {
        this.letra = letra;
        this.nombre = nombre;
    }

    public String nombre() {
        return nombre;
    }

    public static Optional<Dia> desdeLetra(String letra) {
        for (Dia dia : values()) {
            if (dia.letra.equals(letra)) {
                return Optional.of(dia);
            }
        }
        return Optional.empty();
    }
}
