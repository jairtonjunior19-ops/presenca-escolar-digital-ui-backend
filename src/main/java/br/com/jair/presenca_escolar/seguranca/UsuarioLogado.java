package br.com.jair.presenca_escolar.seguranca;

import java.util.UUID;

import br.com.jair.presenca_escolar.model.Perfil;

/**
 * Quem fez a requisição. Basta declarar um parâmetro deste tipo no controller
 * (ver UsuarioLogadoResolver) — ele NUNCA vem do corpo/URL, só do token.
 */
public record UsuarioLogado(UUID id, Perfil perfil, String nome, String email, String tokenHash) {
}
