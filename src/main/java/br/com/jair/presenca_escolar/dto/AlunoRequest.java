package br.com.jair.presenca_escolar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlunoRequest(
        @NotBlank(message = "Informe o nome do aluno.")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.") String nome,
        @NotBlank(message = "Informe a matrícula.")
        @Size(max = 30, message = "A matrícula deve ter no máximo 30 caracteres.") String matricula) {
}
