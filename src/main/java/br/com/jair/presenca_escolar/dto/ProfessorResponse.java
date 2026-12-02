package br.com.jair.presenca_escolar.dto;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import br.com.jair.presenca_escolar.model.Usuario;

/** Nunca devolve senha (nem o hash). */
public record ProfessorResponse(UUID id, String perfil, String nome, String email,
        List<UUID> turmasIds, List<TurmaResumo> turmas) {

    public static ProfessorResponse de(Usuario professor) {
        List<TurmaResumo> turmas = professor.getTurmas().stream()
                .map(TurmaResumo::de)
                .sorted(Comparator.comparing(TurmaResumo::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return new ProfessorResponse(professor.getId(), professor.getPerfil().valor(), professor.getNome(),
                professor.getEmail(), turmas.stream().map(TurmaResumo::id).toList(), turmas);
    }
}
