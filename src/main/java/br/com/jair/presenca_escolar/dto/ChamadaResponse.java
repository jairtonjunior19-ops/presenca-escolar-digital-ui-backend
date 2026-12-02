package br.com.jair.presenca_escolar.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import br.com.jair.presenca_escolar.model.Chamada;
import br.com.jair.presenca_escolar.model.RegistroPresenca;
import br.com.jair.presenca_escolar.model.StatusPresenca;

/** data = dia da aula (AAAA-MM-DD). registros = presente/falta de cada aluno. */
public record ChamadaResponse(UUID id, UUID professorId, String professorNome, UUID turmaId, String turmaNome,
        String materia, String tipoAula, LocalDate data, Instant criadoEm,
        long totalPresentes, long totalFaltas, List<RegistroResponse> registros) {

    public record RegistroResponse(UUID alunoId, String nome, String matricula, String status) {

        static RegistroResponse de(RegistroPresenca registro) {
            return new RegistroResponse(
                    registro.getAluno() == null ? null : registro.getAluno().getId(),
                    registro.getAlunoNome(), registro.getAlunoMatricula(), registro.getStatus().valor());
        }
    }

    public static ChamadaResponse de(Chamada chamada) {
        List<RegistroResponse> registros = chamada.getRegistros().stream().map(RegistroResponse::de).toList();
        long presentes = chamada.getRegistros().stream().filter(r -> r.getStatus() == StatusPresenca.PRESENTE).count();
        return new ChamadaResponse(chamada.getId(),
                chamada.getProfessor() == null ? null : chamada.getProfessor().getId(),
                chamada.getProfessorNome(),
                chamada.getTurma() == null ? null : chamada.getTurma().getId(),
                chamada.getTurmaNome(), chamada.getMateria(), chamada.getTipoAula(), chamada.getData(),
                chamada.getCriadoEm(), presentes, registros.size() - presentes, registros);
    }
}
