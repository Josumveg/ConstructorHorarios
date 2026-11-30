package cemestre.modelo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Un curso del catalogo. Un curso compartido tiene dos carreras. */
public class Curso {

    private final String codigo;
    private final String nombre;
    private final int creditos;
    private final String area;
    private final List<String> carreras;
    private final Map<Integer, Grupo> grupos = new LinkedHashMap<>();

    public Curso(String codigo, String nombre, int creditos, String area,
                 List<String> carreras, List<Grupo> grupos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.creditos = creditos;
        this.area = area;
        this.carreras = List.copyOf(carreras);
        for (Grupo grupo : grupos) {
            this.grupos.put(grupo.numero(), grupo);
        }
    }

    public String codigo() {
        return codigo;
    }

    public String nombre() {
        return nombre;
    }

    public int creditos() {
        return creditos;
    }

    public String area() {
        return area;
    }

    public List<String> carreras() {
        return carreras;
    }

    public Optional<Grupo> grupo(int numero) {
        return Optional.ofNullable(grupos.get(numero));
    }
}
