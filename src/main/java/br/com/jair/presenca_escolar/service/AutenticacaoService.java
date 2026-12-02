package br.com.jair.presenca_escolar.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jair.presenca_escolar.dto.LoginRequest;
import br.com.jair.presenca_escolar.dto.LoginResponse;
import br.com.jair.presenca_escolar.dto.TrocarSenhaRequest;
import br.com.jair.presenca_escolar.dto.UsuarioResponse;
import br.com.jair.presenca_escolar.erro.ErroApi;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.model.Sessao;
import br.com.jair.presenca_escolar.model.Usuario;
import br.com.jair.presenca_escolar.repository.SessaoRepository;
import br.com.jair.presenca_escolar.repository.UsuarioRepository;
import br.com.jair.presenca_escolar.seguranca.LimitadorTentativasLogin;
import br.com.jair.presenca_escolar.seguranca.UsuarioLogado;

@Service
public class AutenticacaoService {

    private static final Duration DURACAO_SESSAO = Duration.ofHours(12);
    private static final String MENSAGEM_LOGIN_INVALIDO = "E-mail, senha ou perfil incorretos.";

    private final UsuarioRepository usuarioRepository;
    private final SessaoRepository sessaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final LimitadorTentativasLogin limitador;
    private final SecureRandom aleatorio = new SecureRandom();

    /** Hash "falso" para o login demorar o mesmo tempo quando o e-mail não existe. */
    private final String hashFalso;

    public AutenticacaoService(UsuarioRepository usuarioRepository, SessaoRepository sessaoRepository,
            PasswordEncoder passwordEncoder, LimitadorTentativasLogin limitador) {
        this.usuarioRepository = usuarioRepository;
        this.sessaoRepository = sessaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.limitador = limitador;
        this.hashFalso = passwordEncoder.encode("senha-que-ninguem-usa");
    }

    @Transactional
    public LoginResponse login(LoginRequest requisicao) {
        String email = normalizarEmail(requisicao.email());
        Perfil perfil = Perfil.deValor(requisicao.perfil());

        limitador.verificar(email);

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        boolean senhaConfere = passwordEncoder.matches(requisicao.senha(),
                usuario == null ? hashFalso : usuario.getSenhaHash());

        if (usuario == null || !senhaConfere || usuario.getPerfil() != perfil) {
            limitador.registrarFalha(email);
            throw ErroApi.naoAutenticado(MENSAGEM_LOGIN_INVALIDO);
        }
        limitador.limpar(email);

        Instant agora = Instant.now();
        sessaoRepository.apagarExpiradas(agora);

        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiraEm = agora.plus(DURACAO_SESSAO);
        sessaoRepository.save(new Sessao(sha256(token), usuario, expiraEm));

        return new LoginResponse(token, expiraEm, UsuarioResponse.de(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioLogado validarToken(String token) {
        if (token == null || token.isBlank() || token.length() > 100) {
            throw ErroApi.naoAutenticado("Sessão inválida. Faça login novamente.");
        }
        String tokenHash = sha256(token);
        Sessao sessao = sessaoRepository.buscarComUsuario(tokenHash)
                .filter(s -> s.getExpiraEm().isAfter(Instant.now()))
                .orElseThrow(() -> ErroApi.naoAutenticado("Sessão expirada. Faça login novamente."));
        Usuario usuario = sessao.getUsuario();
        return new UsuarioLogado(usuario.getId(), usuario.getPerfil(), usuario.getNome(), usuario.getEmail(), tokenHash);
    }

    @Transactional
    public void logout(UsuarioLogado usuario) {
        sessaoRepository.deleteById(usuario.tokenHash());
    }

    @Transactional(readOnly = true)
    public UsuarioResponse eu(UsuarioLogado logado) {
        return usuarioRepository.findById(logado.id())
                .map(UsuarioResponse::de)
                .orElseThrow(() -> ErroApi.naoAutenticado("Usuário não existe mais."));
    }

    /** Troca a própria senha e derruba TODAS as sessões (inclusive a atual). */
    @Transactional
    public void trocarSenha(UsuarioLogado logado, TrocarSenhaRequest requisicao) {
        Usuario usuario = usuarioRepository.findById(logado.id())
                .orElseThrow(() -> ErroApi.naoAutenticado("Usuário não existe mais."));
        if (!passwordEncoder.matches(requisicao.senhaAtual(), usuario.getSenhaHash())) {
            throw ErroApi.requisicaoInvalida("A senha atual está incorreta.");
        }
        validarSenhaNova(requisicao.novaSenha());
        usuario.setSenhaHash(passwordEncoder.encode(requisicao.novaSenha()));
        sessaoRepository.apagarDoUsuario(usuario.getId());
    }

    // ---------- utilidades usadas também por outros services ----------

    public static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    /** BCrypt só considera os primeiros 72 bytes — acima disso recusamos. */
    public static void validarSenhaNova(String senha) {
        if (senha == null || senha.length() < 6) {
            throw ErroApi.requisicaoInvalida("A senha deve ter pelo menos 6 caracteres.");
        }
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw ErroApi.requisicaoInvalida("A senha é longa demais (máximo 72 caracteres simples).");
        }
    }

    private static String sha256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
