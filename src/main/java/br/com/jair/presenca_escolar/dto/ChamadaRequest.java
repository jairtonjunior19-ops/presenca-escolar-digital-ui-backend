package br.com.jair.presenca_escolar.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadaRequest(
        @NotNull(message = "Selecione a turma.") UUID turmaId,
        @NotBlank(message = "Informe a matéria da aula.")
        @Size(max = 100, message = "A matéria deve ter no máximo 100 caracteres.") String materia,
        @NotBlank(message = "Informe o tipo de aula.") String tipoAula,
        @NotEmpty(message = "A chamada precisa ter ao menos um aluno.") List<@Valid @NotNull RegistroRequest> registros) {

    public record RegistroRequest(
            @NotNull(message = "Aluno não informado.") UUID alunoId,
            @NotBlank(message = "Informe presente ou falta.") String status) {
    }
}
