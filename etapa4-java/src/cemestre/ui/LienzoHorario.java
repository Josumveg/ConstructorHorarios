package cemestre.ui;

import cemestre.modelo.Combinacion;
import cemestre.modelo.Dia;
import cemestre.modelo.Horas;
import cemestre.modelo.HorarioSemanal.Clase;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;

/**
 * La cuadricula semanal: una columna por dia y cada clase como un bloque cuya
 * altura es proporcional a su duracion.
 */
class LienzoHorario extends JComponent implements Scrollable {

    private static final long serialVersionUID = 1L;

    static final int MARGEN_HORAS = 52;
    private static final int MARGEN = 10;
    private static final int ALTO_HORA = 40;
    /** En columnas angostas los bloques son mas altos para que quepa el nombre. */
    private static final int ALTO_HORA_ANGOSTO = 66;
    private static final int COLUMNA_ANGOSTA = 105;

    private transient Combinacion combinacion;
    private transient Map<String, Color> colores = Map.of();
    private transient List<Dia> dias = List.of();
    private int primeraHora = 7;
    private int ultimaHora = 18;

    LienzoHorario() {
        ToolTipManager.sharedInstance().registerComponent(this);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                irALaPrimeraClase();
            }
        });
    }

    /** Dias y horas que se muestran: los mismos para todas las combinaciones. */
    void definirRango(List<Combinacion> todas, Map<String, Color> nuevosColores) {
        colores = nuevosColores;
        List<Clase> clases = todas.stream()
                .flatMap(c -> c.horario().clases().stream())
                .toList();
        boolean haySabado = clases.stream().anyMatch(c -> c.bloque().dia() == Dia.SABADO);
        dias = List.of(Dia.values()).subList(0, haySabado ? 6 : 5);
        primeraHora = clases.stream().mapToInt(c -> c.bloque().inicio()).min().orElse(420) / 60;
        ultimaHora = (clases.stream().mapToInt(c -> c.bloque().fin()).max().orElse(1080) + 59) / 60;
        revalidate();
        repaint();
    }

    void mostrar(Combinacion nueva) {
        combinacion = nueva;
        repaint();
        // Despues de acomodar los componentes, para conocer el tamano real
        SwingUtilities.invokeLater(this::irALaPrimeraClase);
    }

    /** En ventanas pequenas se desplaza hasta la primera clase. */
    private void irALaPrimeraClase() {
        if (combinacion != null && getHeight() > 0) {
            combinacion.horario().clases().stream()
                    .mapToInt(c -> c.bloque().inicio())
                    .min()
                    .ifPresent(inicio -> scrollRectToVisible(new Rectangle(
                            0, y(inicio) - MARGEN, 1, getVisibleRect().height)));
        }
    }

    List<Dia> dias() {
        return dias;
    }

    boolean tieneClases(Dia dia) {
        return combinacion != null && combinacion.horario().clases().stream()
                .anyMatch(c -> c.bloque().dia() == dia);
    }

    /** Posicion horizontal de la columna i; i igual a dias da el borde derecho. */
    int xColumna(int i, int ancho) {
        return MARGEN_HORAS + i * (ancho - MARGEN_HORAS - MARGEN) / Math.max(1, dias.size());
    }

    private int y(int minutos) {
        double alto = getHeight() - 2.0 * MARGEN;
        return MARGEN + (int) Math.round(
                (minutos - primeraHora * 60) * alto / ((ultimaHora - primeraHora) * 60));
    }

    private Rectangle rectangulo(Clase clase) {
        int columna = dias.indexOf(clase.bloque().dia());
        int x = xColumna(columna, getWidth()) + 3;
        int ancho = xColumna(columna + 1, getWidth()) - x - 2;
        int arriba = y(clase.bloque().inicio()) + 1;
        return new Rectangle(x, arriba, ancho, y(clase.bloque().fin()) - arriba - 1);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Estilo.suavizar(g2);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        dibujarCuadricula(g2);
        if (combinacion != null) {
            for (Clase clase : combinacion.horario().clases()) {
                dibujarClase(g2, clase);
            }
        }
        g2.dispose();
    }

    private void dibujarCuadricula(Graphics2D g2) {
        g2.setFont(Estilo.fuente(Font.PLAIN, 11f));
        for (int hora = primeraHora; hora <= ultimaHora; hora++) {
            int altura = y(hora * 60);
            g2.setColor(Estilo.LINEA);
            g2.drawLine(MARGEN_HORAS, altura, getWidth() - MARGEN, altura);
            g2.setColor(Estilo.TEXTO_SUAVE);
            String texto = Horas.reloj(hora * 60);
            int ancho = g2.getFontMetrics().stringWidth(texto);
            g2.drawString(texto, MARGEN_HORAS - ancho - 8, altura + 4);
        }
        g2.setColor(Estilo.LINEA);
        for (int i = 0; i <= dias.size(); i++) {
            int x = xColumna(i, getWidth());
            g2.drawLine(x, MARGEN, x, getHeight() - MARGEN);
        }
    }

    /** Codigo y grupo primero, luego el nombre y, si cabe, las horas. */
    private void dibujarClase(Graphics2D base, Clase clase) {
        Rectangle r = rectangulo(clase);
        Color color = colores.getOrDefault(clase.seleccion().curso().codigo(), Estilo.TEXTO_SUAVE);
        Graphics2D g2 = (Graphics2D) base.create();
        g2.setColor(Estilo.aclarar(color, 0.83));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
        g2.setColor(color);
        g2.drawRoundRect(r.x, r.y, r.width - 1, r.height - 1, 10, 10);
        g2.clipRect(r.x, r.y, r.width, r.height);
        g2.fillRect(r.x, r.y, 5, r.height);

        int x = r.x + 9;
        int ancho = r.width - 11;
        Font negrita = Estilo.fuente(Font.BOLD, 12f);
        Font normal = Estilo.fuente(Font.PLAIN, 11f);
        FontMetrics medidas = g2.getFontMetrics(normal);
        int alto = medidas.getHeight();
        int lineas = Math.max(1, (r.height - 6) / alto);

        String codigo = clase.seleccion().curso().codigo();
        String grupo = "Grupo " + clase.seleccion().grupo().numero();
        String junto = codigo + " · " + grupo;
        List<String> encabezado = g2.getFontMetrics(negrita).stringWidth(junto) <= ancho
                ? List.of(junto)
                : List.of(codigo, grupo);
        List<String> nombre = envolver(clase.seleccion().curso().nombre(), medidas, ancho,
                Math.max(1, lineas - encabezado.size()));
        int linea = r.y + 3 + medidas.getAscent();

        g2.setColor(Estilo.TEXTO);
        g2.setFont(negrita);
        for (String texto : encabezado) {
            g2.drawString(texto, x, linea);
            linea += alto;
        }
        g2.setFont(normal);
        for (String texto : nombre) {
            g2.drawString(texto, x, linea);
            linea += alto;
        }
        String horas = Horas.reloj(clase.bloque().inicio()) + "–"
                + Horas.reloj(clase.bloque().fin());
        if (encabezado.size() + nombre.size() < lineas && medidas.stringWidth(horas) <= ancho) {
            g2.setColor(Estilo.TEXTO_SUAVE);
            g2.drawString(horas, x, linea);
        }
        g2.dispose();
    }

    /**
     * Parte el texto por palabras (una palabra mas ancha que la columna se
     * corta con guion); si no cabe en el maximo de lineas termina en puntos
     * suspensivos.
     */
    static List<String> envolver(String texto, FontMetrics medidas, int ancho, int maximo) {
        List<String> lineas = new ArrayList<>();
        String actual = "";
        for (String palabra : texto.split(" ")) {
            while (medidas.stringWidth(palabra) > ancho && palabra.length() > 4) {
                if (!actual.isEmpty()) {
                    lineas.add(actual);
                    actual = "";
                }
                int corte = palabra.length() - 2;
                while (corte > 2 && medidas.stringWidth(palabra.substring(0, corte) + "-") > ancho) {
                    corte--;
                }
                lineas.add(palabra.substring(0, corte) + "-");
                palabra = palabra.substring(corte);
            }
            String prueba = actual.isEmpty() ? palabra : actual + " " + palabra;
            if (medidas.stringWidth(prueba) <= ancho || actual.isEmpty()) {
                actual = prueba;
            } else {
                lineas.add(actual);
                actual = palabra;
            }
        }
        lineas.add(actual);
        boolean sobra = lineas.size() > maximo;
        if (sobra) {
            lineas = new ArrayList<>(lineas.subList(0, maximo));
        }
        for (int i = 0; i < lineas.size(); i++) {
            boolean cortada = sobra && i == lineas.size() - 1;
            lineas.set(i, recortar(lineas.get(i), medidas, ancho, cortada));
        }
        return lineas;
    }

    private static String recortar(String linea, FontMetrics medidas, int ancho,
            boolean conPuntos) {
        if (!conPuntos && medidas.stringWidth(linea) <= ancho) {
            return linea;
        }
        while (!linea.isEmpty() && medidas.stringWidth(linea + "…") > ancho) {
            linea = linea.substring(0, linea.length() - 1);
        }
        return linea + "…";
    }

    @Override
    public String getToolTipText(MouseEvent evento) {
        if (combinacion == null) {
            return null;
        }
        for (Clase clase : combinacion.horario().clases()) {
            if (rectangulo(clase).contains(evento.getPoint())) {
                return "<html><b>" + clase.seleccion().curso().codigo() + " "
                        + clase.seleccion().curso().nombre() + "</b><br>Grupo "
                        + clase.seleccion().grupo().numero() + "<br>"
                        + clase.bloque().dia().nombre() + " "
                        + Horas.reloj(clase.bloque().inicio()) + " – "
                        + Horas.reloj(clase.bloque().fin()) + "<br>"
                        + clase.seleccion().curso().creditos() + " créditos</html>";
            }
        }
        return null;
    }

    private int altoHora() {
        int ancho = getParent() == null ? getWidth() : getParent().getWidth();
        int columna = (ancho - MARGEN_HORAS) / Math.max(1, dias.size());
        return columna < COLUMNA_ANGOSTA ? ALTO_HORA_ANGOSTO : ALTO_HORA;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(400, (ultimaHora - primeraHora) * altoHora() + 2 * MARGEN);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return ALTO_HORA / 2;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return visible.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    /** Se estira si sobra espacio; si no, aparece la barra de desplazamiento. */
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }
}
