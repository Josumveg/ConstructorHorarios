package cemestre.datos;

/** Un archivo de entrada no se puede leer o no tiene el formato esperado. */
public class ErrorDeDatos extends Exception {

    private static final long serialVersionUID = 1L;

    public ErrorDeDatos(String mensaje) {
        super(mensaje);
    }
}
