package br.com.jair.presenca_escolar.seguranca;

import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import br.com.jair.presenca_escolar.erro.ErroApi;

/** Injeta o UsuarioLogado (preenchido pelo interceptor) como parâmetro dos controllers. */
@Component
public class UsuarioLogadoResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return UsuarioLogado.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Object usuario = webRequest.getAttribute(AutenticacaoInterceptor.ATRIBUTO_USUARIO, RequestAttributes.SCOPE_REQUEST);
        if (usuario == null) {
            throw ErroApi.naoAutenticado("Faça login para continuar.");
        }
        return usuario;
    }
}
