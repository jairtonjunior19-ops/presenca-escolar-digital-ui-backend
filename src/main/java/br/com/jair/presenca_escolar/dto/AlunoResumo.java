package br.com.jair.presenca_escolar.dto;

import java.util.UUID;

import br.com.jair.presenca_escolar.model.Aluno;

public record AlunoResumo(UUID id, String nome, String matricula) {

    public static AlunoResumo de(Aluno aluno) {
        return new AlunoResumo(aluno.getId(), aluno.getNome(), aluno.getMatricula());
    }
}
