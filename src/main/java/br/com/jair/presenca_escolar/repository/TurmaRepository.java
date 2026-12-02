package br.com.jair.presenca_escolar.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.jair.presenca_escolar.model.Turma;

public interface TurmaRepository extends JpaRepository<Turma, UUID> {

    List<Turma> findAllByOrderByNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, UUID id);
}
