package cemestre.ui;

import cemestre.explorador.Explorador;
import cemestre.explorador.ObservadorExplorador;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Curso;
import cemestre.modelo.Seleccion;
import cemestre.orden.CriterioOrden;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;

/**
 * Vista 2 del Observer: veredicto, resumen de creditos, medidas del horario y
 * cursos de la combinacion elegida.
 */
class PanelResumen extends JPanel implements ObservadorExplorador {

    private static final long serialVersionUID = 1L;

    private final transient List<CriterioOrden> criterios;
    private final Contenido contenido = new Contenido();
    private final JScrollPane desplazable = new JScrollPane(contenido,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

    PanelResumen(List<CriterioOrden> criterios) {
        super(new BorderLayout());
        this.criterios = List.copyOf(criterios);
        desplazable.setBorder(null);
        desplazable.getVerticalScrollBar().setUnitIncrement(16);
        add(desplazable, BorderLayout.CENTER);
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Estilo.LINEA));
    }

    /** Mas angosto cuando la ventana es pequena, para dejarle espacio al horario. */
    @Override
    public Dimension getPreferredSize() {
        boolean amplio = getParent() == null || getParent().getWidth() > 900;
        return new Dimension(amplio ? 280 : 230, 0);
    }

    @Override
    public void alCambiarLista(Explorador explorador) {
        // La seleccion se notifica despues y redibuja el resumen
    }

    @Override
    public void alCambiarSeleccion(Explorador explorador) {
        contenido.removeAll();
        explorador.seleccion().ifPresentOrElse(c -> {
            mostrarVeredicto(c);
            mostrarCreditos(c);
            mostrarMedidas(c, explorador.criterio());
            mostrarCursos(c, Estilo.coloresPorCurso(explorador.todas()));
        }, () -> agregar(Estilo.parrafo("Sin combinación seleccionada.",
                Font.PLAIN, 13f, Estilo.TEXTO_SUAVE), 0));
        contenido.revalidate();
        contenido.repaint();
        SwingUtilities.invokeLater(() -> desplazable.getVerticalScrollBar().setValue(0));
    }

    private void mostrarVeredicto(Combinacion c) {
        JLabel estado = Estilo.etiqueta(c.estado(), Font.BOLD, 18f, Estilo.colorEstado(c));
        estado.setIcon(new IconoEstado(c.esValida(), 20));
        estado.setIconTextGap(8);
        agregar(estado, 0);
        agregar(Estilo.parrafo(c.motivo(), Font.BOLD, 13f, Estilo.TEXTO), 10);
        agregar(Estilo.parrafo(c.explicacion(), Font.PLAIN, 12f, Estilo.TEXTO_SUAVE), 2);
        if (!c.sugerencia().isEmpty()) {
            agregar(Estilo.parrafo(c.sugerencia(), Font.PLAIN, 12f, Estilo.TEXTO), 10);
        }
    }

    private void mostrarCreditos(Combinacion c) {
        seccion("Resumen de créditos");
        agregar(Estilo.etiqueta(c.creditos() + " créditos", Font.BOLD, 24f, Estilo.TEXTO), 4);
        Map<String, Integer> porCarrera = new LinkedHashMap<>();
        for (Seleccion s : c.selecciones()) {
            Curso curso = s.curso();
            String grupo = curso.carreras().size() == 1
                    ? curso.carreras().get(0)
                    : "Compartidos entre carreras";
            porCarrera.merge(grupo, curso.creditos(), Integer::sum);
        }
        porCarrera.forEach((nombre, creditos) -> agregar(Estilo.parrafo(
                nombre + ": " + creditos, Font.PLAIN, 12f, Estilo.TEXTO_SUAVE), 6));
    }

    /** Una linea por criterio; la del criterio activo va resaltada. */
    private void mostrarMedidas(Combinacion c, CriterioOrden activo) {
        seccion("Su semana");
        for (CriterioOrden criterio : criterios) {
            boolean esActivo = criterio == activo;
            JLabel linea = Estilo.etiqueta(criterio.describir(c),
                    esActivo ? Font.BOLD : Font.PLAIN, 13f, Estilo.TEXTO);
            linea.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            if (esActivo) {
                linea.setOpaque(true);
                linea.setBackground(Estilo.SELECCION);
                linea.setToolTipText("Criterio de orden actual");
            }
            agregar(linea, 2);
        }
    }

    private void mostrarCursos(Combinacion c, Map<String, Color> colores) {
        seccion("Cursos");
        for (Seleccion s : c.selecciones()) {
            // La barra de color es el borde de las dos lineas del curso
            Border marca = BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 5, 0, 0,
                            colores.get(s.curso().codigo())),
                    BorderFactory.createEmptyBorder(0, 8, 0, 0));
            JTextArea nombre = Estilo.parrafo(s.curso().codigo() + " " + s.curso().nombre(),
                    Font.BOLD, 12f, Estilo.TEXTO);
            JTextArea detalle = Estilo.parrafo("Grupo " + s.grupo().numero() + "  ·  "
                    + s.curso().creditos() + " créditos  ·  "
                    + Estilo.nombreArea(s.curso().area()),
                    Font.PLAIN, 11f, Estilo.TEXTO_SUAVE);
            nombre.setBorder(marca);
            detalle.setBorder(marca);
            agregar(nombre, 8);
            agregar(detalle, 0);
        }
    }

    private void seccion(String nombre) {
        agregar(new JSeparator(), 16);
        agregar(Estilo.etiqueta(nombre, Font.BOLD, 13f, Estilo.TEXTO_SUAVE), 12);
    }

    private void agregar(JComponent componente, int espacio) {
        contenido.add(Box.createVerticalStrut(espacio));
        contenido.add(alineado(componente));
    }

    private static JComponent alineado(JComponent componente) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        return componente;
    }

    /** Columna que toma el ancho visible para que los textos se acomoden. */
    private static class Contenido extends JPanel implements Scrollable {

        private static final long serialVersionUID = 1L;

        Contenido() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientacion, int direccion) {
            return r.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
