package br.com.jair.presenca_escolar.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BancoDeDadosConfigTest {

    @Test
    void converteUrlNoFormatoDoNeon() {
        var conexao = BancoDeDadosConfig.converter(
                "postgresql://joao:s3nh%40+x@ep-abc.sa-east-1.aws.neon.tech/presenca?sslmode=require&channel_binding=require");
        assertEquals("jdbc:postgresql://ep-abc.sa-east-1.aws.neon.tech:5432/presenca?sslmode=require&channelBinding=require",
                conexao.jdbcUrl());
        assertEquals("joao", conexao.usuario());
        assertEquals("s3nh@+x", conexao.senha());
    }

    @Test
    void converteUrlDoRenderComPorta() {
        var conexao = BancoDeDadosConfig.converter("postgres://u:p@dpg-xyz-a:6543/banco");
        assertEquals("jdbc:postgresql://dpg-xyz-a:6543/banco", conexao.jdbcUrl());
        assertEquals("u", conexao.usuario());
        assertEquals("p", conexao.senha());
    }

    @Test
    void aceitaUrlJdbcComoEsta() {
        var conexao = BancoDeDadosConfig.converter("jdbc:postgresql://localhost:5432/x?user=a&password=b");
        assertEquals("jdbc:postgresql://localhost:5432/x?user=a&password=b", conexao.jdbcUrl());
        assertNull(conexao.usuario());
    }

    @Test
    void recusaFormatoDesconhecido() {
        assertThrows(IllegalStateException.class, () -> BancoDeDadosConfig.converter("mysql://u:p@h/b"));
    }
}
