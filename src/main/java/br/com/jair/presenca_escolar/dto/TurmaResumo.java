package br.com.jair.presenca_escolar.dto;

import java.util.UUID;

import br.com.jair.presenca_escolar.model.Turma;

public record TurmaResumo(UUID id, String nome) {

    public static TurmaResumo de(Turma turma) {
        return new TurmaResumo(turma.getId(), turma.getNome());
    }
}
