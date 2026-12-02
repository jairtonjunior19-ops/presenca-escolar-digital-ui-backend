package br.com.jair.presenca_escolar.seguranca;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import br.com.jair.presenca_escolar.model.Perfil;

/**
 * Quais perfis podem chamar o controller (na classe) ou a rota (no método).
 * Rota em /api/** SEM esta anotação e sem @RotaPublica é bloqueada (falha fechado).
 */
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface PerfilPermitido {
    Perfil[] value();
}
