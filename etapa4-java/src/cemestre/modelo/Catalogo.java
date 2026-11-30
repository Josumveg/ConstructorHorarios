package cemestre.modelo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Los cursos disponibles, buscados por codigo. */
public class Catalogo {

    private final Map<String, Curso> cursos = new HashMap<>();

    public Catalogo(List<Curso> cursos) {
        for (Curso curso : cursos) {
            this.cursos.put(curso.codigo(), curso);
        }
    }

    public Optional<Curso> curso(String codigo) {
        return Optional.ofNullable(cursos.get(codigo));
    }

    public int cantidad() {
        return cursos.size();
    }
}
