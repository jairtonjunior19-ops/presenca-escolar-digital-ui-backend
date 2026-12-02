package br.com.jair.presenca_escolar.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import br.com.jair.presenca_escolar.seguranca.AutenticacaoInterceptor;
import br.com.jair.presenca_escolar.seguranca.UsuarioLogadoResolver;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AutenticacaoInterceptor autenticacaoInterceptor;
    private final UsuarioLogadoResolver usuarioLogadoResolver;

    public WebConfig(AutenticacaoInterceptor autenticacaoInterceptor, UsuarioLogadoResolver usuarioLogadoResolver) {
        this.autenticacaoInterceptor = autenticacaoInterceptor;
        this.usuarioLogadoResolver = usuarioLogadoResolver;
    }

    /**
     * CORS liberado para qualquer origem: o front (HTML estático) pode estar no
     * Live Server, no GitHub Pages, na Vercel... Isso é seguro aqui porque a API
     * NÃO usa cookie — o login vai no cabeçalho Authorization, que um site
     * estranho não consegue ler nem enviar em nome do usuário.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type")
                .allowCredentials(false)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(autenticacaoInterceptor).addPathPatterns("/api/**");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(usuarioLogadoResolver);
    }
}
