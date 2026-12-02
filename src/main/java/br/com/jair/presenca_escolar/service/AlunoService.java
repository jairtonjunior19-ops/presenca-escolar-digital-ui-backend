package br.com.jair.presenca_escolar.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jair.presenca_escolar.dto.AlunoRequest;
import br.com.jair.presenca_escolar.dto.AlunoResponse;
import br.com.jair.presenca_escolar.erro.ErroApi;
import br.com.jair.presenca_escolar.model.Aluno;
import br.com.jair.presenca_escolar.repository.AlunoRepository;
import br.com.jair.presenca_escolar.repository.RegistroPresencaRepository;

/** Cadastro de alunos. A turma do aluno é definida pela tela de Turmas (TurmaService). */
@Service
public class AlunoService {

    private static final String MATRICULA_EM_USO = "Já existe um aluno cadastrado com esta matrícula.";

    private final AlunoRepository alunoRepository;
    private final RegistroPresencaRepository registroRepository;

    public AlunoService(AlunoRepository alunoRepository, RegistroPresencaRepository registroRepository) {
        this.alunoRepository = alunoRepository;
        this.registroRepository = registroRepository;
    }

    @Transactional(readOnly = true)
    public List<AlunoResponse> listar() {
        return alunoRepository.findAllByOrderByNomeAsc().stream().map(AlunoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public AlunoResponse buscar(UUID id) {
        return AlunoResponse.de(buscarEntidade(id));
    }

    @Transactional
    public AlunoResponse criar(AlunoRequest requisicao) {
        String matricula = requisicao.matricula().trim();
        if (alunoRepository.existsByMatricula(matricula)) {
            throw ErroApi.conflito(MATRICULA_EM_USO);
        }
        Aluno aluno = new Aluno();
        aluno.setNome(requisicao.nome().trim());
        aluno.setMatricula(matricula);
        return AlunoResponse.de(alunoRepository.save(aluno));
    }

    @Transactional
    public AlunoResponse atualizar(UUID id, AlunoRequest requisicao) {
        Aluno aluno = buscarEntidade(id);
        String matricula = requisicao.matricula().trim();
        if (alunoRepository.existsByMatriculaAndIdNot(matricula, id)) {
            throw ErroApi.conflito(MATRICULA_EM_USO);
        }
        aluno.setNome(requisicao.nome().trim());
        aluno.setMatricula(matricula);
        return AlunoResponse.de(aluno);
    }

    /** As chamadas antigas continuam mostrando o aluno (nome/matrícula copiados). */
    @Transactional
    public void excluir(UUID id) {
        buscarEntidade(id);
        registroRepository.desvincularAluno(id);
        alunoRepository.deleteById(id);
    }

    private Aluno buscarEntidade(UUID id) {
        return alunoRepository.findById(id).orElseThrow(() -> ErroApi.naoEncontrado("Aluno não encontrado."));
    }
}
