package br.com.jair.presenca_escolar.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.jair.presenca_escolar.dto.LoginRequest;
import br.com.jair.presenca_escolar.dto.LoginResponse;
import br.com.jair.presenca_escolar.dto.TrocarSenhaRequest;
import br.com.jair.presenca_escolar.dto.UsuarioResponse;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.seguranca.PerfilPermitido;
import br.com.jair.presenca_escolar.seguranca.RotaPublica;
import br.com.jair.presenca_escolar.seguranca.UsuarioLogado;
import br.com.jair.presenca_escolar.service.AutenticacaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@PerfilPermitido({ Perfil.GESTOR, Perfil.PROFESSOR })
public class AutenticacaoController {

    private final AutenticacaoService service;

    public AutenticacaoController(AutenticacaoService service) {
        this.service = service;
    }

    /** Devolve o token que o front manda depois em "Authorization: Bearer <token>". */
    @RotaPublica
    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest requisicao) {
        return service.login(requisicao);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(UsuarioLogado usuario) {
        service.logout(usuario);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/eu")
    public UsuarioResponse eu(UsuarioLogado usuario) {
        return service.eu(usuario);
    }

    @PutMapping("/senha")
    public ResponseEntity<Void> trocarSenha(UsuarioLogado usuario, @RequestBody @Valid TrocarSenhaRequest requisicao) {
        service.trocarSenha(usuario, requisicao);
        return ResponseEntity.noContent().build();
    }
}
