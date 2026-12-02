package br.com.jair.presenca_escolar.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Na edição, senha vazia/nula = manter a senha atual. */
public record ProfessorRequest(
        @NotBlank(message = "Informe o nome do professor.")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.") String nome,
        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "E-mail inválido.")
        @Size(max = 160, message = "O e-mail deve ter no máximo 160 caracteres.") String email,
        @Size(max = 72, message = "A senha deve ter no máximo 72 caracteres.") String senha,
        List<UUID> turmasIds) {
}
