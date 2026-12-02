package br.com.jair.presenca_escolar.dto;

import java.util.List;
import java.util.UUID;

public record TurmaComAlunos(UUID id, String nome, List<AlunoResumo> alunos) {
}
