package cemestre.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Check o equis dentro de un circulo, para que el veredicto no dependa solo
 * del color.
 */
class IconoEstado implements Icon {

    private final boolean cumple;
    private final int lado;

    IconoEstado(boolean cumple, int lado) {
        this.cumple = cumple;
        this.lado = lado;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.scale(lado / 16.0, lado / 16.0);
        g2.setColor(cumple ? Estilo.CUMPLE : Estilo.RECHAZADA);
        g2.fillOval(0, 0, 16, 16);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (cumple) {
            g2.drawPolyline(new int[] {4, 7, 12}, new int[] {8, 11, 5}, 3);
        } else {
            g2.drawLine(5, 5, 11, 11);
            g2.drawLine(11, 5, 5, 11);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return lado;
    }

    @Override
    public int getIconHeight() {
        return lado;
    }
}
