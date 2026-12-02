package br.com.jair.presenca_escolar.erro;

import org.springframework.http.HttpStatus;

/**
 * Erro "esperado" da regra de negócio. Vira uma resposta JSON { "erro": "mensagem" }
 * com o status HTTP certo (veja TratadorDeErros).
 */
public class ErroApi extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final HttpStatus status;

    public ErroApi(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ErroApi requisicaoInvalida(String mensagem) {
        return new ErroApi(HttpStatus.BAD_REQUEST, mensagem);
    }

    public static ErroApi naoAutenticado(String mensagem) {
        return new ErroApi(HttpStatus.UNAUTHORIZED, mensagem);
    }

    public static ErroApi acessoNegado(String mensagem) {
        return new ErroApi(HttpStatus.FORBIDDEN, mensagem);
    }

    public static ErroApi naoEncontrado(String mensagem) {
        return new ErroApi(HttpStatus.NOT_FOUND, mensagem);
    }

    public static ErroApi conflito(String mensagem) {
        return new ErroApi(HttpStatus.CONFLICT, mensagem);
    }

    public static ErroApi muitasTentativas(String mensagem) {
        return new ErroApi(HttpStatus.TOO_MANY_REQUESTS, mensagem);
    }
}
