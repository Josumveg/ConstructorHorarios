package cemestre;

import cemestre.explorador.Explorador;
import cemestre.orden.CriterioOrden;
import cemestre.orden.DiaMasLiviano;
import cemestre.orden.InicioMasTemprano;
import cemestre.orden.MenosDias;
import cemestre.orden.MenosHuecos;
import cemestre.ui.VentanaPrincipal;
import com.formdev.flatlaf.FlatLightLaf;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la etapa 4.
 *
 * Uso: java -jar bin/cemestre.jar [resultados.json] [catalogo.json]
 * Sin argumentos usa los archivos de la carpeta data/.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Path resultados = args.length > 0
                ? Path.of(args[0]) : carpetaDatos().resolve("resultados.json");
        Path catalogo = args.length > 1
                ? Path.of(args[1]) : carpetaDatos().resolve("catalogo_salida.json");
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = crearVentana(resultados, catalogo);
            ventana.setVisible(true);
            ventana.recargar();
        });
    }

    public static VentanaPrincipal crearVentana(Path resultados, Path catalogo) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        // Para agregar un criterio basta una clase nueva en esta lista
        List<CriterioOrden> criterios = List.of(
                new MenosDias(),
                new MenosHuecos(),
                new InicioMasTemprano(),
                new DiaMasLiviano());
        return new VentanaPrincipal(new Explorador(criterios.get(0)), criterios,
                resultados, catalogo);
    }

    /** data/ junto a la carpeta bin/ donde queda el jar. */
    private static Path carpetaDatos() {
        try {
            Path programa = Path.of(Main.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            return programa.getParent().resolveSibling("data");
        } catch (URISyntaxException e) {
            return Path.of("data");
        }
    }
}
