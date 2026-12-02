package cemestre.ui;

import cemestre.explorador.Explorador;
import cemestre.explorador.Filtro;
import cemestre.explorador.ObservadorExplorador;
import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;

/** Lista de combinaciones con su filtro y el selector de criterio. */
class PanelLista extends JPanel implements ObservadorExplorador {

    private static final long serialVersionUID = 1L;

    private final transient Explorador explorador;
    private final transient Map<Filtro, JToggleButton> botones = new EnumMap<>(Filtro.class);
    private final DefaultListModel<Combinacion> modelo = new DefaultListModel<>();
    private final JList<Combinacion> lista = new JList<>(modelo);
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel centro = new JPanel(tarjetas);
    private JComboBox<CriterioOrden> selector;
    /** Evita reaccionar a los cambios que hace el propio panel al actualizarse. */
    private boolean actualizando;

    PanelLista(Explorador explorador, List<CriterioOrden> criterios) {
        super(new BorderLayout());
        this.explorador = explorador;

        add(crearControles(criterios), BorderLayout.NORTH);

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new RenderizadorCombinacion(explorador));
        lista.setFixedCellHeight(94);
        // Un ancho fijo pequeno hace que las tarjetas se ajusten al panel
        lista.setFixedCellWidth(100);
        lista.getAccessibleContext().setAccessibleName("Combinaciones");
        lista.addListSelectionListener(e -> {
            if (!actualizando && !e.getValueIsAdjusting() && lista.getSelectedValue() != null) {
                explorador.seleccionar(lista.getSelectedValue());
            }
        });
        JScrollPane desplazable = new JScrollPane(lista,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        desplazable.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.LINEA));
        desplazable.getVerticalScrollBar().setUnitIncrement(19);

        JLabel vacia = Estilo.etiqueta("No hay combinaciones en este filtro.",
                Font.PLAIN, 13f, Estilo.TEXTO_SUAVE);
        vacia.setHorizontalAlignment(JLabel.CENTER);
        centro.add(desplazable, "lista");
        centro.add(vacia, "vacia");
        add(centro, BorderLayout.CENTER);
    }

    private JComponent crearControles(List<CriterioOrden> criterios) {
        JPanel filtros = new JPanel(new GridLayout(1, 0, 4, 0));
        ButtonGroup grupo = new ButtonGroup();
        for (Filtro filtro : Filtro.values()) {
            JToggleButton boton = new JToggleButton(filtro.nombre());
            boton.putClientProperty("JButton.buttonType", "roundRect");
            boton.setMargin(new Insets(4, 2, 4, 2));
            boton.addActionListener(e -> explorador.filtrar(filtro));
            grupo.add(boton);
            botones.put(filtro, boton);
            filtros.add(boton);
        }

        selector = new JComboBox<>(criterios.toArray(CriterioOrden[]::new));
        selector.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valor,
                    int indice, boolean seleccionado, boolean foco) {
                String nombre = valor == null ? "" : ((CriterioOrden) valor).nombre();
                return super.getListCellRendererComponent(l, nombre, indice, seleccionado, foco);
            }
        });
        selector.addActionListener(e -> {
            if (!actualizando) {
                explorador.ordenarPor((CriterioOrden) selector.getSelectedItem());
            }
        });

        JLabel ordenar = Estilo.etiqueta("Ordenar por", Font.PLAIN, 12f, Estilo.TEXTO_SUAVE);
        ordenar.setDisplayedMnemonic('O');
        ordenar.setLabelFor(selector);

        JPanel controles = new JPanel();
        controles.setLayout(new BoxLayout(controles, BoxLayout.Y_AXIS));
        controles.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        for (JComponent c : List.of(filtros, ordenar, selector)) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        controles.add(filtros);
        controles.add(Box.createVerticalStrut(12));
        controles.add(ordenar);
        controles.add(Box.createVerticalStrut(4));
        controles.add(selector);
        return controles;
    }

    @Override
    public void alCambiarLista(Explorador origen) {
        actualizando = true;
        botones.forEach((filtro, boton) -> {
            // Nombre y cantidad en dos lineas para que quepa cualquier numero
            boton.setText("<html><center>" + filtro.nombre() + "<br><b>"
                    + origen.cantidad(filtro) + "</b></center></html>");
            boton.setSelected(filtro == origen.filtro());
        });
        selector.setSelectedItem(origen.criterio());
        modelo.clear();
        modelo.addAll(origen.visibles());
        tarjetas.show(centro, modelo.isEmpty() ? "vacia" : "lista");
        actualizando = false;
    }

    @Override
    public void alCambiarSeleccion(Explorador origen) {
        actualizando = true;
        origen.seleccion().ifPresentOrElse(
                c -> lista.setSelectedValue(c, true), lista::clearSelection);
        actualizando = false;
    }
}
