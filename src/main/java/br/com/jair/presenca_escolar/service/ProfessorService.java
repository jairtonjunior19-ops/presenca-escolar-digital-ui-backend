package br.com.jair.presenca_escolar.service;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jair.presenca_escolar.dto.ProfessorRequest;
import br.com.jair.presenca_escolar.dto.ProfessorResponse;
import br.com.jair.presenca_escolar.erro.ErroApi;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.model.Turma;
import br.com.jair.presenca_escolar.model.Usuario;
import br.com.jair.presenca_escolar.repository.ChamadaRepository;
import br.com.jair.presenca_escolar.repository.SessaoRepository;
import br.com.jair.presenca_escolar.repository.TurmaRepository;
import br.com.jair.presenca_escolar.repository.UsuarioRepository;

@Service
public class ProfessorService {

    private static final String EMAIL_EM_USO = "Já existe um usuário cadastrado com este e-mail.";

    private final UsuarioRepository usuarioRepository;
    private final TurmaRepository turmaRepository;
    private final ChamadaRepository chamadaRepository;
    private final SessaoRepository sessaoRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(UsuarioRepository usuarioRepository, TurmaRepository turmaRepository,
            ChamadaRepository chamadaRepository, SessaoRepository sessaoRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.turmaRepository = turmaRepository;
        this.chamadaRepository = chamadaRepository;
        this.sessaoRepository = sessaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<ProfessorResponse> listar() {
        return usuarioRepository.findByPerfilOrderByNomeAsc(Perfil.PROFESSOR).stream()
                .map(ProfessorResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfessorResponse buscar(UUID id) {
        return ProfessorResponse.de(buscarEntidade(id));
    }

    @Transactional
    public ProfessorResponse criar(ProfessorRequest requisicao) {
        String email = AutenticacaoService.normalizarEmail(requisicao.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw ErroApi.conflito(EMAIL_EM_USO);
        }
        AutenticacaoService.validarSenhaNova(requisicao.senha());

        Usuario professor = new Usuario();
        professor.setPerfil(Perfil.PROFESSOR);
        professor.setNome(requisicao.nome().trim());
        professor.setEmail(email);
        professor.setSenhaHash(passwordEncoder.encode(requisicao.senha()));
        professor.getTurmas().addAll(resolverTurmas(requisicao.turmasIds()));

        return ProfessorResponse.de(usuarioRepository.save(professor));
    }

    @Transactional
    public ProfessorResponse atualizar(UUID id, ProfessorRequest requisicao) {
        Usuario professor = buscarEntidade(id);

        String email = AutenticacaoService.normalizarEmail(requisicao.email());
        if (usuarioRepository.existsByEmailAndIdNot(email, id)) {
            throw ErroApi.conflito(EMAIL_EM_USO);
        }
        professor.setNome(requisicao.nome().trim());
        professor.setEmail(email);

        // Senha em branco na edição = manter a atual.
        if (requisicao.senha() != null && !requisicao.senha().isBlank()) {
            AutenticacaoService.validarSenhaNova(requisicao.senha());
            professor.setSenhaHash(passwordEncoder.encode(requisicao.senha()));
            sessaoRepository.apagarDoUsuario(id); // senha nova derruba as sessões abertas
            professor = buscarEntidade(id);
        }

        if (requisicao.turmasIds() != null) {
            professor.getTurmas().clear();
            professor.getTurmas().addAll(resolverTurmas(requisicao.turmasIds()));
        }
        return ProfessorResponse.de(usuarioRepository.save(professor));
    }

    /** O histórico de chamadas fica (com o nome copiado); só perde o vínculo com o professor. */
    @Transactional
    public void excluir(UUID id) {
        buscarEntidade(id);
        chamadaRepository.desvincularProfessor(id);
        sessaoRepository.apagarDoUsuario(id);
        usuarioRepository.delete(buscarEntidade(id));
    }

    private Usuario buscarEntidade(UUID id) {
        return usuarioRepository.findByIdAndPerfil(id, Perfil.PROFESSOR)
                .orElseThrow(() -> ErroApi.naoEncontrado("Professor não encontrado."));
    }

    private Set<Turma> resolverTurmas(List<UUID> turmasIds) {
        if (turmasIds == null || turmasIds.isEmpty()) {
            return new HashSet<>();
        }
        Set<UUID> ids = new LinkedHashSet<>(turmasIds);
        if (ids.contains(null)) {
            throw ErroApi.requisicaoInvalida("Lista de turmas com item vazio.");
        }
        List<Turma> turmas = turmaRepository.findAllById(ids);
        if (turmas.size() != ids.size()) {
            throw ErroApi.requisicaoInvalida("Uma ou mais turmas não foram encontradas.");
        }
        return new HashSet<>(turmas);
    }
}
