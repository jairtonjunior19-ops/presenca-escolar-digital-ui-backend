package br.com.jair.presenca_escolar.dto;

import java.util.UUID;

import br.com.jair.presenca_escolar.model.Usuario;

public record UsuarioResponse(UUID id, String perfil, String nome, String email) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getPerfil().valor(), usuario.getNome(), usuario.getEmail());
    }
}
