package br.com.jair.presenca_escolar.dto;

import java.util.List;
import java.util.UUID;

public record TurmaResponse(UUID id, String nome, long totalAlunos, List<UUID> alunosIds) {
}
