package cemestre.modelo;

/** Formato de horas y duraciones dadas en minutos. */
public final class Horas {

    private Horas() {
    }

    public static String reloj(int minutos) {
        return String.format("%d:%02d", minutos / 60, minutos % 60);
    }

    public static String duracion(int minutos) {
        int horas = minutos / 60;
        int resto = minutos % 60;
        if (horas == 0) {
            return resto + " min";
        }
        return resto == 0 ? horas + " h" : horas + " h " + resto + " min";
    }
}
