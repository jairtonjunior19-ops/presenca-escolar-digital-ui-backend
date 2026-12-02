package br.com.jair.presenca_escolar.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.jair.presenca_escolar.dto.ChamadaResponse;
import br.com.jair.presenca_escolar.dto.PainelGestorResponse;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.seguranca.PerfilPermitido;
import br.com.jair.presenca_escolar.service.ChamadaService;
import br.com.jair.presenca_escolar.service.PainelService;

/** Visão geral e registros de presença (somente gestor). */
@RestController
@PerfilPermitido(Perfil.GESTOR)
public class GestorController {

    private final PainelService painelService;
    private final ChamadaService chamadaService;

    public GestorController(PainelService painelService, ChamadaService chamadaService) {
        this.painelService = painelService;
        this.chamadaService = chamadaService;
    }

    @GetMapping("/api/painel")
    public PainelGestorResponse painel() {
        return painelService.gestor();
    }

    /** Ex.: /api/presencas?professorId=...&turmaId=... (os dois filtros são opcionais). */
    @GetMapping("/api/presencas")
    public List<ChamadaResponse> presencas(@RequestParam(required = false) UUID professorId,
            @RequestParam(required = false) UUID turmaId) {
        return chamadaService.listar(professorId, turmaId);
    }
}
