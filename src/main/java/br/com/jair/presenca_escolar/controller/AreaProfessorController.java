package br.com.jair.presenca_escolar.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.jair.presenca_escolar.dto.ChamadaRequest;
import br.com.jair.presenca_escolar.dto.ChamadaResponse;
import br.com.jair.presenca_escolar.dto.PainelProfessorResponse;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.seguranca.PerfilPermitido;
import br.com.jair.presenca_escolar.seguranca.UsuarioLogado;
import br.com.jair.presenca_escolar.service.ChamadaService;
import br.com.jair.presenca_escolar.service.PainelService;
import jakarta.validation.Valid;

/**
 * Área do professor logado. O professor é SEMPRE o dono do token
 * (nunca um id vindo da URL/corpo), então um professor não enxerga dados de outro.
 */
@RestController
@RequestMapping("/api/professor")
@PerfilPermitido(Perfil.PROFESSOR)
public class AreaProfessorController {

    private final PainelService painelService;
    private final ChamadaService chamadaService;

    public AreaProfessorController(PainelService painelService, ChamadaService chamadaService) {
        this.painelService = painelService;
        this.chamadaService = chamadaService;
    }

    @GetMapping("/painel")
    public PainelProfessorResponse painel(UsuarioLogado professor) {
        return painelService.professor(professor);
    }

    @GetMapping("/chamadas")
    public List<ChamadaResponse> minhasChamadas(UsuarioLogado professor) {
        return chamadaService.listarDoProfessor(professor);
    }

    @PostMapping("/chamadas")
    public ResponseEntity<ChamadaResponse> registrarChamada(UsuarioLogado professor,
            @RequestBody @Valid ChamadaRequest requisicao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chamadaService.registrar(professor, requisicao));
    }
}
