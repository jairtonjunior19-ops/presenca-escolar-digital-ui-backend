package br.com.jair.presenca_escolar.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.jair.presenca_escolar.dto.ProfessorRequest;
import br.com.jair.presenca_escolar.dto.ProfessorResponse;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.seguranca.PerfilPermitido;
import br.com.jair.presenca_escolar.service.ProfessorService;
import jakarta.validation.Valid;

/** Cadastro de professores (somente gestor). */
@RestController
@RequestMapping("/api/professores")
@PerfilPermitido(Perfil.GESTOR)
public class ProfessorController {

    private final ProfessorService service;

    public ProfessorController(ProfessorService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProfessorResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ProfessorResponse buscar(@PathVariable UUID id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ProfessorResponse> criar(@RequestBody @Valid ProfessorRequest requisicao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(requisicao));
    }

    @PutMapping("/{id}")
    public ProfessorResponse atualizar(@PathVariable UUID id, @RequestBody @Valid ProfessorRequest requisicao) {
        return service.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
