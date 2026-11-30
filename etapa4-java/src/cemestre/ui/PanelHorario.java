package cemestre.ui;

import cemestre.explorador.Explorador;
import cemestre.explorador.ObservadorExplorador;
import cemestre.modelo.Dia;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

/** Vista 1 del Observer: el horario semanal de la combinacion elegida. */
class PanelHorario extends JPanel implements ObservadorExplorador {

    private static final long serialVersionUID = 1L;

    private final JLabel titulo = Estilo.etiqueta(" ", Font.BOLD, 18f, Estilo.TEXTO);
    private final JLabel posicion = Estilo.etiqueta(" ", Font.PLAIN, 12f, Estilo.TEXTO_SUAVE);
    private final LienzoHorario lienzo = new LienzoHorario();
    private final CabeceraDias cabecera = new CabeceraDias();

    PanelHorario() {
        super(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        textos.add(titulo);
        textos.add(posicion);
        add(textos, BorderLayout.NORTH);

        JScrollPane desplazable = new JScrollPane(lienzo,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        desplazable.setBorder(null);
        desplazable.setColumnHeaderView(cabecera);
        desplazable.getViewport().setBackground(Color.WHITE);
        add(desplazable, BorderLayout.CENTER);
    }

    @Override
    public void alCambiarLista(Explorador explorador) {
        lienzo.definirRango(explorador.todas(), Estilo.coloresPorCurso(explorador.todas()));
        cabecera.repaint();
    }

    @Override
    public void alCambiarSeleccion(Explorador explorador) {
        explorador.seleccion().ifPresentOrElse(c -> {
            titulo.setText("Combinación " + c.id());
            int puesto = explorador.visibles().indexOf(c) + 1;
            posicion.setText("Puesto " + puesto + " de " + explorador.visibles().size()
                    + "  ·  Orden: " + explorador.criterio().nombre()
                    + "  ·  " + explorador.criterio().describir(c));
            lienzo.mostrar(c);
        }, () -> {
            titulo.setText("Horario semanal");
            posicion.setText("Seleccione una combinación para ver su horario.");
            lienzo.mostrar(null);
        });
        cabecera.repaint();
    }

    /** Nombres de los dias, fijos arriba; en gris los dias sin clases. */
    private class CabeceraDias extends JComponent {

        private static final long serialVersionUID = 1L;

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(0, 30);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Estilo.suavizar(g2);
            g2.setColor(Estilo.FONDO_SUAVE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int i = 0;
            for (Dia dia : lienzo.dias()) {
                boolean ocupado = lienzo.tieneClases(dia);
                g2.setFont(Estilo.fuente(ocupado ? Font.BOLD : Font.PLAIN, 12f));
                g2.setColor(ocupado ? Estilo.TEXTO : Estilo.TEXTO_SUAVE);
                int izquierda = lienzo.xColumna(i, lienzo.getWidth());
                int ancho = lienzo.xColumna(i + 1, lienzo.getWidth()) - izquierda;
                int texto = g2.getFontMetrics().stringWidth(dia.nombre());
                g2.drawString(dia.nombre(), izquierda + (ancho - texto) / 2, 20);
                i++;
            }
            g2.setColor(Estilo.LINEA);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            g2.dispose();
        }
    }
}
