package br.com.jair.presenca_escolar.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.jair.presenca_escolar.model.RegistroPresenca;

public interface RegistroPresencaRepository extends JpaRepository<RegistroPresenca, UUID> {

    /** Antes de excluir um aluno: o histórico fica (com nome/matrícula copiados), só perde o vínculo. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update RegistroPresenca r set r.aluno = null where r.aluno.id = :alunoId")
    void desvincularAluno(@Param("alunoId") UUID alunoId);
}
