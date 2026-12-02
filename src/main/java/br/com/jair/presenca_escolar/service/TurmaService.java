package br.com.jair.presenca_escolar.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jair.presenca_escolar.dto.TurmaRequest;
import br.com.jair.presenca_escolar.dto.TurmaResponse;
import br.com.jair.presenca_escolar.erro.ErroApi;
import br.com.jair.presenca_escolar.model.Aluno;
import br.com.jair.presenca_escolar.model.Turma;
import br.com.jair.presenca_escolar.repository.AlunoRepository;
import br.com.jair.presenca_escolar.repository.ChamadaRepository;
import br.com.jair.presenca_escolar.repository.TurmaRepository;
import br.com.jair.presenca_escolar.repository.UsuarioRepository;

@Service
public class TurmaService {

    private static final String NOME_EM_USO = "Já existe uma turma com este nome.";

    private final TurmaRepository turmaRepository;
    private final AlunoRepository alunoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ChamadaRepository chamadaRepository;

    public TurmaService(TurmaRepository turmaRepository, AlunoRepository alunoRepository,
            UsuarioRepository usuarioRepository, ChamadaRepository chamadaRepository) {
        this.turmaRepository = turmaRepository;
        this.alunoRepository = alunoRepository;
        this.usuarioRepository = usuarioRepository;
        this.chamadaRepository = chamadaRepository;
    }

    @Transactional(readOnly = true)
    public List<TurmaResponse> listar() {
        // Uma consulta de turmas + uma de alunos (em vez de uma por turma).
        Map<UUID, List<UUID>> alunosPorTurma = new HashMap<>();
        for (Aluno aluno : alunoRepository.findAll()) {
            if (aluno.getTurma() != null) {
                alunosPorTurma.computeIfAbsent(aluno.getTurma().getId(), k -> new ArrayList<>()).add(aluno.getId());
            }
        }
        return turmaRepository.findAllByOrderByNomeAsc().stream()
                .map(turma -> {
                    List<UUID> ids = alunosPorTurma.getOrDefault(turma.getId(), List.of());
                    return new TurmaResponse(turma.getId(), turma.getNome(), ids.size(), ids);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public TurmaResponse buscar(UUID id) {
        return paraResposta(buscarEntidade(id));
    }

    @Transactional
    public TurmaResponse criar(TurmaRequest requisicao) {
        String nome = requisicao.nome().trim();
        if (turmaRepository.existsByNomeIgnoreCase(nome)) {
            throw ErroApi.conflito(NOME_EM_USO);
        }
        Turma turma = new Turma();
        turma.setNome(nome);
        turma = turmaRepository.save(turma);
        sincronizarAlunos(turma, requisicao.alunosIds());
        return paraResposta(turma);
    }

    @Transactional
    public TurmaResponse atualizar(UUID id, TurmaRequest requisicao) {
        Turma turma = buscarEntidade(id);
        String nome = requisicao.nome().trim();
        if (turmaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw ErroApi.conflito(NOME_EM_USO);
        }
        turma.setNome(nome);
        if (requisicao.alunosIds() != null) {
            sincronizarAlunos(turma, requisicao.alunosIds());
        }
        return paraResposta(turma);
    }

    /**
     * Excluir a turma: os alunos ficam sem turma, os professores perdem o vínculo
     * e as chamadas antigas continuam no histórico (com o nome da turma copiado).
     */
    @Transactional
    public void excluir(UUID id) {
        buscarEntidade(id);
        alunoRepository.removerTodosDaTurma(id);
        usuarioRepository.desvincularTurmaDeTodos(id);
        chamadaRepository.desvincularTurma(id);
        turmaRepository.deleteById(id);
    }

    /**
     * alunosIds é a lista COMPLETA da turma: quem está na lista entra (mesmo vindo
     * de outra turma — o aluno só pode estar em uma), quem não está sai.
     */
    private void sincronizarAlunos(Turma turma, List<UUID> alunosIds) {
        Set<UUID> ids = alunosIds == null ? Set.of() : new LinkedHashSet<>(alunosIds);
        if (ids.contains(null)) {
            throw ErroApi.requisicaoInvalida("Lista de alunos com item vazio.");
        }
        List<Aluno> novos = alunoRepository.findAllById(ids);
        if (novos.size() != ids.size()) {
            throw ErroApi.requisicaoInvalida("Um ou mais alunos não foram encontrados.");
        }
        for (Aluno atual : alunoRepository.findByTurmaIdOrderByNomeAsc(turma.getId())) {
            if (!ids.contains(atual.getId())) {
                atual.setTurma(null);
            }
        }
        for (Aluno aluno : novos) {
            aluno.setTurma(turma);
        }
        alunoRepository.flush();
    }

    private TurmaResponse paraResposta(Turma turma) {
        List<UUID> ids = alunoRepository.findByTurmaIdOrderByNomeAsc(turma.getId()).stream().map(Aluno::getId).toList();
        return new TurmaResponse(turma.getId(), turma.getNome(), ids.size(), ids);
    }

    private Turma buscarEntidade(UUID id) {
        return turmaRepository.findById(id).orElseThrow(() -> ErroApi.naoEncontrado("Turma não encontrada."));
    }
}
