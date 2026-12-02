package br.com.jair.presenca_escolar.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.jair.presenca_escolar.model.Sessao;

public interface SessaoRepository extends JpaRepository<Sessao, String> {

    @Query("select s from Sessao s join fetch s.usuario where s.tokenHash = :tokenHash")
    Optional<Sessao> buscarComUsuario(@Param("tokenHash") String tokenHash);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Sessao s where s.expiraEm < :agora")
    void apagarExpiradas(@Param("agora") Instant agora);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Sessao s where s.usuario.id = :usuarioId")
    void apagarDoUsuario(@Param("usuarioId") UUID usuarioId);
}
