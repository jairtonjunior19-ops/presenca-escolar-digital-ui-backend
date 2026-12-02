package br.com.jair.presenca_escolar.dto;

import java.util.List;

public record PainelGestorResponse(long totalProfessores, long totalAlunos, long totalTurmas, long totalChamadas,
        List<ChamadaResponse> ultimosRegistros) {
}
