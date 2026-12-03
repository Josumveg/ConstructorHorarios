package cemestre.datos;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Lectura de JSON con errores claros, comun a los dos adaptadores. */
final class LectorJson {

    private LectorJson() {
    }

    static JsonObject leerArchivo(Path ruta) throws ErrorDeDatos {
        try {
            String texto = Files.readString(ruta, StandardCharsets.UTF_8);
            return objeto(JsonParser.parseString(texto), ruta.getFileName().toString());
        } catch (NoSuchFileException e) {
            throw new ErrorDeDatos("No existe el archivo " + ruta);
        } catch (IOException e) {
            throw new ErrorDeDatos("No se pudo leer " + ruta);
        } catch (JsonParseException e) {
            throw new ErrorDeDatos(ruta.getFileName() + " no es un JSON válido");
        }
    }

    static JsonObject objeto(JsonElement elemento, String donde) throws ErrorDeDatos {
        if (!elemento.isJsonObject()) {
            throw new ErrorDeDatos(donde + ": se esperaba un objeto JSON");
        }
        return elemento.getAsJsonObject();
    }

    static JsonElement campo(JsonObject objeto, String nombre, String donde) throws ErrorDeDatos {
        JsonElement valor = objeto.get(nombre);
        if (valor == null) {
            throw new ErrorDeDatos(donde + ": falta el campo \"" + nombre + "\"");
        }
        return valor;
    }

    static JsonArray lista(JsonObject objeto, String nombre, String donde) throws ErrorDeDatos {
        JsonElement valor = campo(objeto, nombre, donde);
        if (!valor.isJsonArray()) {
            throw tipoInvalido(donde, nombre, "una lista");
        }
        return valor.getAsJsonArray();
    }

    static String texto(JsonObject objeto, String nombre, String donde) throws ErrorDeDatos {
        return comoTexto(campo(objeto, nombre, donde), donde, nombre);
    }

    static List<String> textos(JsonObject objeto, String nombre, String donde) throws ErrorDeDatos {
        List<String> valores = new ArrayList<>();
        for (JsonElement elemento : lista(objeto, nombre, donde)) {
            valores.add(comoTexto(elemento, donde, nombre));
        }
        return valores;
    }

    static int entero(JsonObject objeto, String nombre, String donde) throws ErrorDeDatos {
        JsonElement valor = campo(objeto, nombre, donde);
        if (valor.isJsonPrimitive() && valor.getAsJsonPrimitive().isNumber()
                && valor.getAsDouble() == valor.getAsInt()) {
            return valor.getAsInt();
        }
        throw tipoInvalido(donde, nombre, "un número entero");
    }

    static boolean logico(JsonObject objeto, String nombre, String donde) throws ErrorDeDatos {
        JsonElement valor = campo(objeto, nombre, donde);
        if (valor.isJsonPrimitive() && valor.getAsJsonPrimitive().isBoolean()) {
            return valor.getAsBoolean();
        }
        throw tipoInvalido(donde, nombre, "true o false");
    }

    private static String comoTexto(JsonElement valor, String donde, String nombre)
            throws ErrorDeDatos {
        if (valor.isJsonPrimitive() && valor.getAsJsonPrimitive().isString()) {
            return valor.getAsString();
        }
        throw tipoInvalido(donde, nombre, "texto");
    }

    private static ErrorDeDatos tipoInvalido(String donde, String nombre, String esperado) {
        return new ErrorDeDatos(donde + ": el campo \"" + nombre + "\" debe ser " + esperado);
    }
}
