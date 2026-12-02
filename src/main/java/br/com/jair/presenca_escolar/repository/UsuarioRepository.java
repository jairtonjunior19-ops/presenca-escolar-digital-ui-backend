package br.com.jair.presenca_escolar.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.jair.presenca_escolar.model.Perfil;
import br.com.jair.presenca_escolar.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);

    boolean existsByPerfil(Perfil perfil);

    long countByPerfil(Perfil perfil);

    @EntityGraph(attributePaths = "turmas")
    List<Usuario> findByPerfilOrderByNomeAsc(Perfil perfil);

    @EntityGraph(attributePaths = "turmas")
    Optional<Usuario> findByIdAndPerfil(UUID id, Perfil perfil);

    /** Tira a turma de todos os professores (usado antes de excluir a turma). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "DELETE FROM professor_turma WHERE turma_id = :turmaId", nativeQuery = true)
    void desvincularTurmaDeTodos(@Param("turmaId") UUID turmaId);
}
