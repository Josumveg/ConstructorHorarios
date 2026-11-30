package cemestre.modelo;

/**
 * La regla de politica que violo una combinacion, con el nombre que exporta
 * Prolog. Una regla nueva se muestra con su nombre.
 */
public record Regla(String nombre) {

    public String titulo() {
        return switch (nombre) {
            case "balance_carreras" -> "Balance entre carreras";
            case "limite_area" -> "Límite por área";
            case "incompatibilidad" -> "Cursos incompatibles";
            default -> nombre.replace('_', ' ');
        };
    }

    public String descripcion() {
        return switch (nombre) {
            case "balance_carreras" ->
                    "Una carrera aporta más créditos de los que permite la política.";
            case "limite_area" ->
                    "Hay más cursos de una misma área de los permitidos.";
            case "incompatibilidad" ->
                    "Incluye dos cursos declarados incompatibles.";
            default -> "No cumple la regla \"" + nombre + "\" de la política.";
        };
    }
}
