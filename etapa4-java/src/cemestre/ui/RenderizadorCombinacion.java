package cemestre.ui;

import cemestre.explorador.Explorador;
import cemestre.modelo.Combinacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.Border;

/** Dibuja cada combinacion de la lista como una tarjeta con su veredicto y razon. */
class RenderizadorCombinacion implements ListCellRenderer<Combinacion> {

    private static final Border BORDE = borde(0, Estilo.LINEA);
    private static final Border BORDE_ELEGIDA = borde(4, Estilo.ACENTO);

    private final Explorador explorador;
    private final JPanel tarjeta = new JPanel(new GridLayout(4, 1, 0, 1));
    private final JPanel encabezado = new JPanel(new BorderLayout(8, 0));
    private final JLabel titulo = Estilo.etiqueta(" ", Font.BOLD, 13f, Estilo.TEXTO);
    private final JLabel estado = Estilo.etiqueta(" ", Font.BOLD, 12f, Estilo.TEXTO);
    private final JLabel motivo = Estilo.etiqueta(" ", Font.PLAIN, 12f, Estilo.TEXTO);
    private final JLabel cursos = Estilo.etiqueta(" ", Font.PLAIN, 12f, Estilo.TEXTO);
    private final JLabel detalle = Estilo.etiqueta(" ", Font.PLAIN, 12f, Estilo.TEXTO_SUAVE);

    RenderizadorCombinacion(Explorador explorador) {
        this.explorador = explorador;
        encabezado.setOpaque(false);
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(estado, BorderLayout.EAST);
        tarjeta.add(encabezado);
        tarjeta.add(motivo);
        tarjeta.add(cursos);
        tarjeta.add(detalle);
    }

    /** Linea separadora abajo y, en la elegida, una barra a la izquierda. */
    private static Border borde(int barra, Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.LINEA),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, barra, 0, 0, color),
                        BorderFactory.createEmptyBorder(8, 14 - barra, 8, 14)));
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Combinacion> lista,
            Combinacion combinacion, int indice, boolean seleccionada, boolean conFoco) {
        titulo.setText((indice + 1) + ".  Combinación " + combinacion.id());
        estado.setText(combinacion.estado());
        estado.setForeground(Estilo.colorEstado(combinacion));
        estado.setIcon(new IconoEstado(combinacion.esValida(), 14));
        motivo.setText(combinacion.motivo());
        motivo.setForeground(Estilo.colorEstado(combinacion));
        cursos.setText(combinacion.selecciones().stream()
                .map(s -> s.curso().codigo())
                .collect(Collectors.joining("  ·  ")));
        String resumen = explorador.criterio().describir(combinacion)
                + "  ·  " + combinacion.creditos() + " créditos";
        detalle.setText(resumen);
        tarjeta.setBorder(seleccionada ? BORDE_ELEGIDA : BORDE);
        tarjeta.setBackground(seleccionada ? Estilo.SELECCION : lista.getBackground());
        return tarjeta;
    }
}
