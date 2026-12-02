package br.com.jair.presenca_escolar.seguranca;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import br.com.jair.presenca_escolar.erro.ErroApi;

/**
 * Freio contra adivinhação de senha: depois de 10 erros seguidos no mesmo e-mail,
 * bloqueia por 15 minutos. Fica em memória (zera se a API reiniciar) — suficiente
 * para um servidor único.
 */
@Component
public class LimitadorTentativasLogin {

    private static final int MAX_FALHAS = 10;
    private static final Duration JANELA = Duration.ofMinutes(15);

    private record Contagem(int falhas, Instant inicio) {
    }

    private final Map<String, Contagem> falhasPorEmail = new ConcurrentHashMap<>();

    public void verificar(String email) {
        Contagem contagem = falhasPorEmail.get(email);
        if (contagem == null) {
            return;
        }
        if (contagem.inicio().plus(JANELA).isBefore(Instant.now())) {
            falhasPorEmail.remove(email);
            return;
        }
        if (contagem.falhas() >= MAX_FALHAS) {
            throw ErroApi.muitasTentativas("Muitas tentativas de login. Aguarde 15 minutos e tente novamente.");
        }
    }

    public void registrarFalha(String email) {
        falhasPorEmail.merge(email, new Contagem(1, Instant.now()), (atual, nova) ->
                atual.inicio().plus(JANELA).isBefore(Instant.now())
                        ? nova
                        : new Contagem(atual.falhas() + 1, atual.inicio()));
        if (falhasPorEmail.size() > 10_000) {
            Instant limite = Instant.now().minus(JANELA);
            falhasPorEmail.entrySet().removeIf(e -> e.getValue().inicio().isBefore(limite));
        }
    }

    public void limpar(String email) {
        falhasPorEmail.remove(email);
    }
}
