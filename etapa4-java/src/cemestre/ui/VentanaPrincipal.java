package cemestre.ui;

import cemestre.datos.AdaptadorCatalogoC;
import cemestre.datos.AdaptadorResultadosProlog;
import cemestre.datos.ErrorDeDatos;
import cemestre.datos.FuenteCatalogo;
import cemestre.datos.FuenteCombinaciones;
import cemestre.explorador.Explorador;
import cemestre.modelo.Catalogo;
import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.nio.file.Path;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Arma la ventana, registra las vistas en el explorador y carga los archivos. */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Explorador explorador;
    private final JLabel archivos = Estilo.etiqueta(" ", Font.PLAIN, 11f, Estilo.TEXTO_SUAVE);
    private transient Path rutaResultados;
    private transient Path rutaCatalogo;

    public VentanaPrincipal(Explorador explorador, List<CriterioOrden> criterios,
            Path rutaResultados, Path rutaCatalogo) {
        super("CEmestre · Explorador de horarios");
        this.explorador = explorador;
        this.rutaResultados = rutaResultados;
        this.rutaCatalogo = rutaCatalogo;

        PanelLista lista = new PanelLista(explorador, criterios);
        PanelHorario horario = new PanelHorario();
        PanelResumen resumen = new PanelResumen(criterios);
        explorador.agregarObservador(lista);
        explorador.agregarObservador(horario);
        explorador.agregarObservador(resumen);

        JPanel detalle = new JPanel(new BorderLayout());
        detalle.add(horario, BorderLayout.CENTER);
        detalle.add(resumen, BorderLayout.EAST);
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, lista, detalle);
        // El tamano inicial nunca es mayor que la pantalla disponible
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int ancho = Math.min(1360, pantalla.width);
        division.setDividerLocation(ancho < 1200 ? 270 : 300);
        lista.setMinimumSize(new Dimension(260, 0));

        archivos.setBorder(BorderFactory.createEmptyBorder(4, 14, 5, 14));
        add(crearBarra(), BorderLayout.NORTH);
        add(division, BorderLayout.CENTER);
        add(archivos, BorderLayout.SOUTH);

        atajo(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "recargar", this::recargar);
        atajo(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK), "abrir",
                this::abrirResultados);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(Math.min(980, pantalla.width),
                Math.min(560, pantalla.height)));
        setSize(ancho, Math.min(860, pantalla.height));
        setLocationRelativeTo(null);
    }

    private JComponent crearBarra() {
        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        marca.add(Estilo.etiqueta("CEmestre", Font.BOLD, 20f, Estilo.TEXTO));
        marca.add(Estilo.etiqueta("Explorador de horarios", Font.PLAIN, 13f, Estilo.TEXTO_SUAVE));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.add(boton("Abrir resultados…", "Elegir otro archivo de Prolog (Ctrl+O)",
                this::abrirResultados));
        acciones.add(boton("Abrir catálogo…", "Elegir otro catálogo de la etapa en C",
                this::abrirCatalogo));
        acciones.add(boton("Recargar", "Volver a leer los archivos (F5)", this::recargar));

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.LINEA),
                BorderFactory.createEmptyBorder(10, 6, 10, 6)));
        barra.add(marca, BorderLayout.WEST);
        barra.add(acciones, BorderLayout.EAST);
        return barra;
    }

    private JButton boton(String texto, String ayuda, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setToolTipText(ayuda);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private void atajo(KeyStroke tecla, String nombre, Runnable accion) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, nombre);
        getRootPane().getActionMap().put(nombre, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    public void recargar() {
        cargar(rutaResultados, rutaCatalogo);
    }

    private void abrirResultados() {
        Path elegido = elegirArchivo("Resultados de Prolog", rutaResultados);
        if (elegido != null) {
            cargar(elegido, rutaCatalogo);
        }
    }

    private void abrirCatalogo() {
        Path elegido = elegirArchivo("Catálogo de la etapa en C", rutaCatalogo);
        if (elegido != null) {
            cargar(rutaResultados, elegido);
        }
    }

    private Path elegirArchivo(String titulo, Path actual) {
        JFileChooser selector = new JFileChooser(actual.toAbsolutePath().getParent().toFile());
        selector.setDialogTitle(titulo);
        selector.setFileFilter(new FileNameExtensionFilter("Archivos JSON", "json"));
        return selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION
                ? selector.getSelectedFile().toPath()
                : null;
    }

    /** Si algo falla se avisa y se conserva lo que ya estaba cargado. */
    private void cargar(Path resultados, Path catalogo) {
        try {
            FuenteCatalogo fuenteCatalogo = new AdaptadorCatalogoC(catalogo);
            FuenteCombinaciones fuente = new AdaptadorResultadosProlog(resultados);
            Catalogo cursos = fuenteCatalogo.cargar();
            List<Combinacion> combinaciones = fuente.cargar(cursos);
            rutaResultados = resultados;
            rutaCatalogo = catalogo;
            explorador.cargar(combinaciones);
            archivos.setText(combinaciones.size() + " combinaciones de " + resultados
                    + "  ·  " + cursos.cantidad() + " cursos de " + catalogo);
        } catch (ErrorDeDatos e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "No se pudieron cargar los datos", JOptionPane.ERROR_MESSAGE);
        }
    }
}
