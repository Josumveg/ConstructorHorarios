package cemestre.modelo;

import java.util.List;

/** Un grupo de un curso, con sus bloques de la semana. */
public class Grupo {

    private final int numero;
    private final List<Bloque> bloques;

    public Grupo(int numero, List<Bloque> bloques) {
        this.numero = numero;
        this.bloques = List.copyOf(bloques);
    }

    public int numero() {
        return numero;
    }

    public List<Bloque> bloques() {
        return bloques;
    }
}
