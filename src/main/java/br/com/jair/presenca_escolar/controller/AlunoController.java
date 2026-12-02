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

import br.com.jair.presenca_escolar.dto.AlunoRequest;
import br.com.jair.presenca_escolar.dto.AlunoResponse;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.seguranca.PerfilPermitido;
import br.com.jair.presenca_escolar.service.AlunoService;
import jakarta.validation.Valid;

/** Cadastro de alunos (somente gestor). */
@RestController
@RequestMapping("/api/alunos")
@PerfilPermitido(Perfil.GESTOR)
public class AlunoController {

    private final AlunoService service;

    public AlunoController(AlunoService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlunoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public AlunoResponse buscar(@PathVariable UUID id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<AlunoResponse> criar(@RequestBody @Valid AlunoRequest requisicao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(requisicao));
    }

    @PutMapping("/{id}")
    public AlunoResponse atualizar(@PathVariable UUID id, @RequestBody @Valid AlunoRequest requisicao) {
        return service.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
