package cemestre.datos;

import cemestre.modelo.Bloque;
import cemestre.modelo.Catalogo;
import cemestre.modelo.Curso;
import cemestre.modelo.Dia;
import cemestre.modelo.Grupo;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter: convierte el catalogo JSON que exporta la etapa 1 (C) en el modelo
 * de objetos. Los campos que la interfaz no usa se ignoran.
 */
public class AdaptadorCatalogoC implements FuenteCatalogo {

    private final Path ruta;

    public AdaptadorCatalogoC(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public Catalogo cargar() throws ErrorDeDatos {
        JsonObject raiz = LectorJson.leerArchivo(ruta);
        List<Curso> cursos = new ArrayList<>();
        for (JsonElement elemento : LectorJson.lista(raiz, "cursos", "catálogo")) {
            cursos.add(adaptarCurso(LectorJson.objeto(elemento, "catálogo")));
        }
        return new Catalogo(cursos);
    }

    private Curso adaptarCurso(JsonObject json) throws ErrorDeDatos {
        String codigo = LectorJson.texto(json, "codigo", "catálogo");
        String donde = "catálogo, curso " + codigo;
        List<Grupo> grupos = new ArrayList<>();
        for (JsonElement elemento : LectorJson.lista(json, "grupos", donde)) {
            grupos.add(adaptarGrupo(LectorJson.objeto(elemento, donde), donde));
        }
        return new Curso(codigo,
                         LectorJson.texto(json, "nombre", donde),
                         LectorJson.entero(json, "creditos", donde),
                         LectorJson.texto(json, "area", donde),
                         LectorJson.textos(json, "carreras", donde),
                         grupos);
    }

    private Grupo adaptarGrupo(JsonObject json, String donde) throws ErrorDeDatos {
        List<Bloque> bloques = new ArrayList<>();
        for (JsonElement elemento : LectorJson.lista(json, "bloques", donde)) {
            bloques.add(adaptarBloque(LectorJson.objeto(elemento, donde), donde));
        }
        return new Grupo(LectorJson.entero(json, "numero_grupo", donde), bloques);
    }

    private Bloque adaptarBloque(JsonObject json, String donde) throws ErrorDeDatos {
        String letra = LectorJson.texto(json, "dia", donde);
        Dia dia = Dia.desdeLetra(letra)
                .orElseThrow(() -> new ErrorDeDatos(donde + ": día inválido \"" + letra + "\""));
        int inicio = aMinutos(LectorJson.entero(json, "hora_inicio", donde), donde);
        int fin = aMinutos(LectorJson.entero(json, "hora_fin", donde), donde);
        if (fin <= inicio) {
            throw new ErrorDeDatos(donde + ": un bloque termina antes de empezar");
        }
        return new Bloque(dia, inicio, fin);
    }

    /** El catalogo usa HHMM (730 es 7:30). */
    private int aMinutos(int hhmm, String donde) throws ErrorDeDatos {
        int horas = hhmm / 100;
        int minutos = hhmm % 100;
        if (hhmm < 0 || horas > 23 || minutos > 59) {
            throw new ErrorDeDatos(donde + ": hora inválida " + hhmm);
        }
        return horas * 60 + minutos;
    }
}
