package br.com.jair.presenca_escolar.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** alunosIds = lista COMPLETA de alunos da turma (quem ficar de fora sai da turma). Nulo = não mexer. */
public record TurmaRequest(
        @NotBlank(message = "Informe o nome da turma.")
        @Size(max = 80, message = "O nome da turma deve ter no máximo 80 caracteres.") String nome,
        List<UUID> alunosIds) {
}
