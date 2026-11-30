package cemestre.datos;

import cemestre.modelo.Catalogo;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Curso;
import cemestre.modelo.Grupo;
import cemestre.modelo.Seleccion;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter: convierte el resultados.json de la etapa 3 (Prolog) en objetos
 * Combinacion. Prolog solo exporta codigo y numero de grupo, asi que el resto
 * se une desde el catalogo.
 */
public class AdaptadorResultadosProlog implements FuenteCombinaciones {

    private final Path ruta;
    private final FabricaCombinaciones fabrica = new FabricaCombinaciones();

    public AdaptadorResultadosProlog(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public List<Combinacion> cargar(Catalogo catalogo) throws ErrorDeDatos {
        JsonObject raiz = LectorJson.leerArchivo(ruta);
        List<Combinacion> combinaciones = new ArrayList<>();
        for (JsonElement elemento : LectorJson.lista(raiz, "combinaciones", "resultados")) {
            combinaciones.add(adaptar(LectorJson.objeto(elemento, "resultados"), catalogo));
        }
        return combinaciones;
    }

    private Combinacion adaptar(JsonObject json, Catalogo catalogo) throws ErrorDeDatos {
        int id = LectorJson.entero(json, "id", "resultados");
        String donde = "resultados, combinación " + id;

        List<Seleccion> selecciones = new ArrayList<>();
        for (JsonElement elemento : LectorJson.lista(json, "selecciones", donde)) {
            JsonObject par = LectorJson.objeto(elemento, donde);
            Curso curso = buscar(catalogo, LectorJson.texto(par, "curso", donde), donde);
            int numero = LectorJson.entero(par, "grupo", donde);
            Grupo grupo = curso.grupo(numero).orElseThrow(() -> new ErrorDeDatos(
                    donde + ": el catálogo no tiene el grupo " + numero + " de " + curso.codigo()));
            selecciones.add(new Seleccion(curso, grupo));
        }

        List<Curso> cursosAQuitar = new ArrayList<>();
        for (String codigo : LectorJson.textos(json, "cursos_a_quitar", donde)) {
            cursosAQuitar.add(buscar(catalogo, codigo, donde));
        }

        String razon = LectorJson.campo(json, "razon", donde).isJsonNull()
                ? null
                : LectorJson.texto(json, "razon", donde);
        return fabrica.crear(id, selecciones, LectorJson.logico(json, "cumple", donde),
                             razon, cursosAQuitar);
    }

    private Curso buscar(Catalogo catalogo, String codigo, String donde) throws ErrorDeDatos {
        return catalogo.curso(codigo).orElseThrow(() -> new ErrorDeDatos(
                donde + ": el curso " + codigo + " no está en el catálogo. "
                + "Verifique que el catálogo sea el de estos resultados."));
    }
}
