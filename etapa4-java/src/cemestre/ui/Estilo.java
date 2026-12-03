package cemestre.ui;

import cemestre.modelo.Combinacion;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.UIManager;

/**
 * Colores y textos comunes. Los textos tienen contraste de al menos 4.5:1
 * sobre blanco y los colores de curso son la paleta Okabe-Ito, distinguible
 * con daltonismo.
 */
final class Estilo {

    static final Color TEXTO = new Color(0x1F2430);
    static final Color TEXTO_SUAVE = new Color(0x565F70);
    static final Color CUMPLE = new Color(0x17663C);
    static final Color RECHAZADA = new Color(0xB3261E);
    static final Color LINEA = new Color(0xE3E6EC);
    static final Color FONDO_SUAVE = new Color(0xF5F7FA);
    static final Color ACENTO = new Color(0x1D5FBF);
    static final Color SELECCION = new Color(0xE3EEFB);

    private static final Color[] CURSOS = {
        new Color(0x0072B2), new Color(0xE69F00), new Color(0x009E73), new Color(0xCC79A7),
        new Color(0xD55E00), new Color(0x56B4E9), new Color(0xB8A800), new Color(0x555555),
    };

    private Estilo() {
    }

    /**
     * Un color por curso, igual en todas las combinaciones cargadas para que
     * se reconozca al compararlas.
     */
    static Map<String, Color> coloresPorCurso(List<Combinacion> combinaciones) {
        List<String> codigos = combinaciones.stream()
                .flatMap(c -> c.selecciones().stream())
                .map(s -> s.curso().codigo())
                .distinct()
                .sorted()
                .toList();
        Map<String, Color> colores = new HashMap<>();
        for (int i = 0; i < codigos.size(); i++) {
            colores.put(codigos.get(i), CURSOS[i % CURSOS.length]);
        }
        return colores;
    }

    /** Mezcla el color con blanco; proporcion 0 deja el color igual. */
    static Color aclarar(Color color, double proporcion) {
        return new Color(
                (int) (color.getRed() + (255 - color.getRed()) * proporcion),
                (int) (color.getGreen() + (255 - color.getGreen()) * proporcion),
                (int) (color.getBlue() + (255 - color.getBlue()) * proporcion));
    }

    static Color colorEstado(Combinacion combinacion) {
        return combinacion.esValida() ? CUMPLE : RECHAZADA;
    }

    /** Suavizado para lo que se dibuja a mano, con las preferencias del sistema. */
    static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Object sistema = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (sistema instanceof Map<?, ?> preferencias) {
            g.addRenderingHints(preferencias);
        }
    }

    static Font fuente(int estilo, float tamano) {
        return UIManager.getFont("Label.font").deriveFont(estilo, tamano);
    }

    static JLabel etiqueta(String texto, int estilo, float tamano, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(estilo, tamano));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    /** Texto de varias lineas que se acomoda al ancho disponible. */
    static JTextArea parrafo(String texto, int estilo, float tamano, Color color) {
        JTextArea area = new JTextArea(texto);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setFont(fuente(estilo, tamano));
        area.setForeground(color);
        return area;
    }

    static String nombreArea(String area) {
        return switch (area) {
            case "matematica" -> "Matemática";
            case "fisica_quimica" -> "Física y química";
            case "computacion" -> "Computación";
            case "electronica" -> "Electrónica";
            case "industrial" -> "Industrial";
            case "humanidades" -> "Humanidades";
            default -> area;
        };
    }
}
