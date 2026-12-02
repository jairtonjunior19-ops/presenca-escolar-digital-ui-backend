package br.com.jair.presenca_escolar;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Sobe a aplicação inteira num H2 em memória (não precisa de PostgreSQL para rodar os testes). */
@SpringBootTest(properties = "DATABASE_URL=jdbc:h2:mem:testes;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
class PresencaEscolarApplicationTests {

    @Test
    void contextoCarrega() {
    }
}
