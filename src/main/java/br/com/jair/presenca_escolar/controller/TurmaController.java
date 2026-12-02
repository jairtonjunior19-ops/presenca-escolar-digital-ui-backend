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

import br.com.jair.presenca_escolar.dto.TurmaRequest;
import br.com.jair.presenca_escolar.dto.TurmaResponse;
import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.seguranca.PerfilPermitido;
import br.com.jair.presenca_escolar.service.TurmaService;
import jakarta.validation.Valid;

/** Cadastro de turmas e de quais alunos estão em cada uma (somente gestor). */
@RestController
@RequestMapping("/api/turmas")
@PerfilPermitido(Perfil.GESTOR)
public class TurmaController {

    private final TurmaService service;

    public TurmaController(TurmaService service) {
        this.service = service;
    }

    @GetMapping
    public List<TurmaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public TurmaResponse buscar(@PathVariable UUID id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<TurmaResponse> criar(@RequestBody @Valid TurmaRequest requisicao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(requisicao));
    }

    @PutMapping("/{id}")
    public TurmaResponse atualizar(@PathVariable UUID id, @RequestBody @Valid TurmaRequest requisicao) {
        return service.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
