package br.com.jair.presenca_escolar.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.model.Usuario;
import br.com.jair.presenca_escolar.repository.UsuarioRepository;

/**
 * Na primeira vez que a API sobe num banco vazio, cria o gestor padrão
 * (o mesmo que o front usava): gestor@uapi.edu.br / gestor123.
 * TROQUE essa senha (PUT /api/auth/senha) antes de usar de verdade.
 */
@Component
public class DadosIniciais implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DadosIniciais(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.existsByPerfil(Perfil.GESTOR)) {
            return;
        }
        Usuario gestor = new Usuario();
        gestor.setPerfil(Perfil.GESTOR);
        gestor.setNome("Gestor Geral");
        gestor.setEmail("gestor@uapi.edu.br");
        gestor.setSenhaHash(passwordEncoder.encode("gestor123"));
        usuarioRepository.save(gestor);
        log.warn("Gestor padrão criado: gestor@uapi.edu.br / gestor123 — troque a senha!");
    }
}
