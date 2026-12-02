package br.com.jair.presenca_escolar.seguranca;

import java.util.Arrays;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import br.com.jair.presenca_escolar.erro.ErroApi;
import br.com.jair.presenca_escolar.service.AutenticacaoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Roda antes de toda rota /api/**:
 * 1) rota pública → passa;
 * 2) lê "Authorization: Bearer <token>" e valida a sessão no banco;
 * 3) confere se o perfil do usuário está em @PerfilPermitido.
 */
@Component
public class AutenticacaoInterceptor implements HandlerInterceptor {

    public static final String ATRIBUTO_USUARIO = "usuarioLogado";

    private final AutenticacaoService autenticacaoService;

    public AutenticacaoInterceptor(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod metodo)) {
            return true; // pré-voo do CORS, arquivos estáticos etc.
        }

        if (metodo.hasMethodAnnotation(RotaPublica.class) || metodo.getBeanType().isAnnotationPresent(RotaPublica.class)) {
            return true;
        }

        String cabecalho = request.getHeader("Authorization");
        if (cabecalho == null || !cabecalho.regionMatches(true, 0, "Bearer ", 0, 7)) {
            throw ErroApi.naoAutenticado("Faça login para continuar.");
        }
        UsuarioLogado usuario = autenticacaoService.validarToken(cabecalho.substring(7).trim());

        PerfilPermitido permitido = metodo.getMethodAnnotation(PerfilPermitido.class);
        if (permitido == null) {
            permitido = metodo.getBeanType().getAnnotation(PerfilPermitido.class);
        }
        if (permitido == null || Arrays.stream(permitido.value()).noneMatch(p -> p == usuario.perfil())) {
            throw ErroApi.acessoNegado("Seu perfil não tem acesso a este recurso.");
        }

        request.setAttribute(ATRIBUTO_USUARIO, usuario);
        return true;
    }
}
