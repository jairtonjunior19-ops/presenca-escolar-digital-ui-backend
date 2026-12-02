package br.com.jair.presenca_escolar.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.jair.presenca_escolar.model.Chamada;

/**
 * Os registros (alunos) de cada chamada são carregados em lote
 * (hibernate.default_batch_fetch_size), evitando uma consulta por chamada.
 */
public interface ChamadaRepository extends JpaRepository<Chamada, UUID> {

    List<Chamada> findAllByOrderByCriadoEmDesc();

    List<Chamada> findByProfessorIdOrderByCriadoEmDesc(UUID professorId);

    List<Chamada> findByTurmaIdOrderByCriadoEmDesc(UUID turmaId);

    List<Chamada> findByProfessorIdAndTurmaIdOrderByCriadoEmDesc(UUID professorId, UUID turmaId);

    List<Chamada> findTop8ByOrderByCriadoEmDesc();

    List<Chamada> findTop5ByProfessorIdOrderByCriadoEmDesc(UUID professorId);

    long countByProfessorId(UUID professorId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Chamada c set c.turma = null where c.turma.id = :turmaId")
    void desvincularTurma(@Param("turmaId") UUID turmaId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Chamada c set c.professor = null where c.professor.id = :professorId")
    void desvincularProfessor(@Param("professorId") UUID professorId);
}
