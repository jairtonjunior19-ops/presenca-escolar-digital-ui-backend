package br.com.jair.presenca_escolar.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.jair.presenca_escolar.model.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, UUID> {

    @EntityGraph(attributePaths = "turma")
    List<Aluno> findAllByOrderByNomeAsc();

    List<Aluno> findByTurmaIdOrderByNomeAsc(UUID turmaId);

    List<Aluno> findByTurmaIdInOrderByNomeAsc(Collection<UUID> turmasIds);

    boolean existsByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, UUID id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Aluno a set a.turma = null where a.turma.id = :turmaId")
    void removerTodosDaTurma(@Param("turmaId") UUID turmaId);
}
