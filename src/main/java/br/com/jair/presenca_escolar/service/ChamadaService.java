package br.com.jair.presenca_escolar.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jair.presenca_escolar.dto.ChamadaRequest;
import br.com.jair.presenca_escolar.dto.ChamadaResponse;
import br.com.jair.presenca_escolar.erro.ErroApi;
import br.com.jair.presenca_escolar.model.Aluno;
import br.com.jair.presenca_escolar.model.Chamada;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.model.RegistroPresenca;
import br.com.jair.presenca_escolar.model.StatusPresenca;
import br.com.jair.presenca_escolar.model.Turma;
import br.com.jair.presenca_escolar.model.Usuario;
import br.com.jair.presenca_escolar.repository.AlunoRepository;
import br.com.jair.presenca_escolar.repository.ChamadaRepository;
import br.com.jair.presenca_escolar.repository.UsuarioRepository;
import br.com.jair.presenca_escolar.seguranca.UsuarioLogado;

@Service
public class ChamadaService {

    /** O servidor (Render, Docker...) costuma rodar em UTC: "hoje" é sempre o de Brasília. */
    public static final ZoneId FUSO_ESCOLA = ZoneId.of("America/Sao_Paulo");

    public static final List<String> TIPOS_AULA = List.of("Aula Normal", "Reposição", "Avaliação");

    private final ChamadaRepository chamadaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;

    public ChamadaService(ChamadaRepository chamadaRepository, UsuarioRepository usuarioRepository,
            AlunoRepository alunoRepository) {
        this.chamadaRepository = chamadaRepository;
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
    }

    /** Visão do gestor: todas as chamadas, com filtros opcionais. Mais recentes primeiro. */
    @Transactional(readOnly = true)
    public List<ChamadaResponse> listar(UUID professorId, UUID turmaId) {
        List<Chamada> chamadas;
        if (professorId != null && turmaId != null) {
            chamadas = chamadaRepository.findByProfessorIdAndTurmaIdOrderByCriadoEmDesc(professorId, turmaId);
        } else if (professorId != null) {
            chamadas = chamadaRepository.findByProfessorIdOrderByCriadoEmDesc(professorId);
        } else if (turmaId != null) {
            chamadas = chamadaRepository.findByTurmaIdOrderByCriadoEmDesc(turmaId);
        } else {
            chamadas = chamadaRepository.findAllByOrderByCriadoEmDesc();
        }
        return chamadas.stream().map(ChamadaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ChamadaResponse> listarDoProfessor(UsuarioLogado professor) {
        return chamadaRepository.findByProfessorIdOrderByCriadoEmDesc(professor.id()).stream()
                .map(ChamadaResponse::de)
                .toList();
    }

    /**
     * Regras:
     * - o professor só registra chamada de turma vinculada a ele;
     * - a lista enviada tem que ser exatamente os alunos atuais da turma (nem a mais, nem a menos);
     * - a data é definida pelo servidor (hoje, em Brasília) — o front não escolhe.
     */
    @Transactional
    public ChamadaResponse registrar(UsuarioLogado logado, ChamadaRequest requisicao) {
        Usuario professor = usuarioRepository.findByIdAndPerfil(logado.id(), Perfil.PROFESSOR)
                .orElseThrow(() -> ErroApi.naoAutenticado("Professor não encontrado. Faça login novamente."));

        Turma turma = professor.getTurmas().stream()
                .filter(t -> t.getId().equals(requisicao.turmaId()))
                .findFirst()
                .orElseThrow(() -> ErroApi.acessoNegado("Esta turma não está atribuída a você."));

        String tipoAula = TIPOS_AULA.stream()
                .filter(t -> t.equalsIgnoreCase(requisicao.tipoAula().trim()))
                .findFirst()
                .orElseThrow(() -> ErroApi.requisicaoInvalida("Tipo de aula inválido. Use: " + String.join(", ", TIPOS_AULA) + "."));

        List<Aluno> alunosDaTurma = alunoRepository.findByTurmaIdOrderByNomeAsc(turma.getId());
        if (alunosDaTurma.isEmpty()) {
            throw ErroApi.requisicaoInvalida("Não há alunos cadastrados nesta turma.");
        }

        Map<UUID, StatusPresenca> statusPorAluno = new HashMap<>();
        for (ChamadaRequest.RegistroRequest registro : requisicao.registros()) {
            StatusPresenca status = StatusPresenca.deValor(registro.status());
            if (status == null) {
                throw ErroApi.requisicaoInvalida("Status inválido: use \"presente\" ou \"falta\".");
            }
            if (statusPorAluno.put(registro.alunoId(), status) != null) {
                throw ErroApi.requisicaoInvalida("O mesmo aluno aparece duas vezes na chamada.");
            }
        }

        Set<UUID> idsDaTurma = alunosDaTurma.stream().map(Aluno::getId).collect(Collectors.toSet());
        if (!idsDaTurma.equals(statusPorAluno.keySet())) {
            throw ErroApi.conflito("A lista de alunos desta turma mudou. Selecione a turma de novo e refaça a chamada.");
        }

        Chamada chamada = new Chamada();
        chamada.setProfessor(professor);
        chamada.setProfessorNome(professor.getNome());
        chamada.setTurma(turma);
        chamada.setTurmaNome(turma.getNome());
        chamada.setMateria(requisicao.materia().trim());
        chamada.setTipoAula(tipoAula);
        chamada.setData(LocalDate.now(FUSO_ESCOLA));

        for (Aluno aluno : alunosDaTurma) {
            RegistroPresenca registro = new RegistroPresenca();
            registro.setAluno(aluno);
            registro.setAlunoNome(aluno.getNome());
            registro.setAlunoMatricula(aluno.getMatricula());
            registro.setStatus(statusPorAluno.get(aluno.getId()));
            chamada.adicionarRegistro(registro);
        }

        return ChamadaResponse.de(chamadaRepository.save(chamada));
    }
}
