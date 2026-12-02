package br.com.jair.presenca_escolar.dto;

import java.util.UUID;

import br.com.jair.presenca_escolar.model.Aluno;

public record AlunoResponse(UUID id, String nome, String matricula, UUID turmaId, String turmaNome) {

    public static AlunoResponse de(Aluno aluno) {
        return new AlunoResponse(aluno.getId(), aluno.getNome(), aluno.getMatricula(),
                aluno.getTurma() == null ? null : aluno.getTurma().getId(),
                aluno.getTurma() == null ? null : aluno.getTurma().getNome());
    }
}
