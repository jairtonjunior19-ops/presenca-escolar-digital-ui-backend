package br.com.jair.presenca_escolar.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jair.presenca_escolar.dto.AlunoResumo;
import br.com.jair.presenca_escolar.dto.ChamadaResponse;
import br.com.jair.presenca_escolar.dto.PainelGestorResponse;
import br.com.jair.presenca_escolar.dto.PainelProfessorResponse;
import br.com.jair.presenca_escolar.dto.TurmaComAlunos;
import br.com.jair.presenca_escolar.dto.UsuarioResponse;
import br.com.jair.presenca_escolar.erro.ErroApi;
import br.com.jair.presenca_escolar.model.Aluno;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.model.Turma;
import br.com.jair.presenca_escolar.model.Usuario;
import br.com.jair.presenca_escolar.repository.AlunoRepository;
import br.com.jair.presenca_escolar.repository.ChamadaRepository;
import br.com.jair.presenca_escolar.repository.TurmaRepository;
import br.com.jair.presenca_escolar.repository.UsuarioRepository;
import br.com.jair.presenca_escolar.seguranca.UsuarioLogado;

/** Dados das telas iniciais (gestor e professor), cada uma numa requisição só. */
@Service
public class PainelService {

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final TurmaRepository turmaRepository;
    private final ChamadaRepository chamadaRepository;

    public PainelService(UsuarioRepository usuarioRepository, AlunoRepository alunoRepository,
            TurmaRepository turmaRepository, ChamadaRepository chamadaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.turmaRepository = turmaRepository;
        this.chamadaRepository = chamadaRepository;
    }

    @Transactional(readOnly = true)
    public PainelGestorResponse gestor() {
        return new PainelGestorResponse(
                usuarioRepository.countByPerfil(Perfil.PROFESSOR),
                alunoRepository.count(),
                turmaRepository.count(),
                chamadaRepository.count(),
                chamadaRepository.findTop8ByOrderByCriadoEmDesc().stream().map(ChamadaResponse::de).toList());
    }

    /** Turmas do professor já com os alunos (para montar a chamada) + números + últimas 5 chamadas. */
    @Transactional(readOnly = true)
    public PainelProfessorResponse professor(UsuarioLogado logado) {
        Usuario professor = usuarioRepository.findByIdAndPerfil(logado.id(), Perfil.PROFESSOR)
                .orElseThrow(() -> ErroApi.naoAutenticado("Professor não encontrado. Faça login novamente."));

        List<Turma> turmas = professor.getTurmas().stream()
                .sorted(Comparator.comparing(Turma::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
        Set<UUID> turmasIds = turmas.stream().map(Turma::getId).collect(Collectors.toSet());

        List<Aluno> alunos = turmasIds.isEmpty() ? List.of() : alunoRepository.findByTurmaIdInOrderByNomeAsc(turmasIds);
        Map<UUID, List<AlunoResumo>> alunosPorTurma = alunos.stream().collect(Collectors.groupingBy(
                a -> a.getTurma().getId(),
                Collectors.mapping(AlunoResumo::de, Collectors.toList())));

        List<TurmaComAlunos> turmasComAlunos = turmas.stream()
                .map(t -> new TurmaComAlunos(t.getId(), t.getNome(), alunosPorTurma.getOrDefault(t.getId(), List.of())))
                .toList();

        return new PainelProfessorResponse(
                UsuarioResponse.de(professor),
                turmasComAlunos,
                turmas.size(),
                alunos.size(),
                chamadaRepository.countByProfessorId(professor.getId()),
                chamadaRepository.findTop5ByProfessorIdOrderByCriadoEmDesc(professor.getId()).stream()
                        .map(ChamadaResponse::de).toList());
    }
}
