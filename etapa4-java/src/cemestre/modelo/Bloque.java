package cemestre.modelo;

/** Franja de clase. Las horas se guardan en minutos desde medianoche. */
public record Bloque(Dia dia, int inicio, int fin) {

    public Bloque {
        if (inicio < 0 || fin > 24 * 60 || fin <= inicio) {
            throw new IllegalArgumentException("horario invalido: " + inicio + " a " + fin);
        }
    }

    public int duracion() {
        return fin - inicio;
    }
}
