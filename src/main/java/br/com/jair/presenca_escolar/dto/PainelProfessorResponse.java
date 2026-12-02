package br.com.jair.presenca_escolar.dto;

import java.util.List;

public record PainelProfessorResponse(UsuarioResponse professor, List<TurmaComAlunos> turmas, long totalTurmas,
        long totalAlunos, long totalChamadas, List<ChamadaResponse> ultimasChamadas) {
}
