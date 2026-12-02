package br.com.jair.presenca_escolar.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import com.zaxxer.hikari.HikariDataSource;

/**
 * Monta a conexão com o banco a partir de UMA variável: DATABASE_URL.
 *
 * Aceita os dois formatos:
 *   postgresql://usuario:senha@host:5432/banco?sslmode=require   (o que Neon, Render, Supabase... entregam)
 *   jdbc:postgresql://host:5432/banco?user=...&password=...      (formato JDBC "puro")
 */
@Configuration
public class BancoDeDadosConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.hikari")
    public HikariDataSource dataSource(Environment env) {
        String databaseUrl = env.getProperty("DATABASE_URL");
        if (databaseUrl == null || databaseUrl.isBlank()) {
            throw new IllegalStateException(
                    "DATABASE_URL não definida. Crie o arquivo .env (veja .env.example) "
                            + "ou defina a variável de ambiente DATABASE_URL com a URL do PostgreSQL.");
        }

        ConexaoBanco conexao = converter(databaseUrl.trim());

        DataSourceProperties propriedades = new DataSourceProperties();
        propriedades.setUrl(conexao.jdbcUrl());
        propriedades.setUsername(conexao.usuario());
        propriedades.setPassword(conexao.senha());
        return propriedades.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    record ConexaoBanco(String jdbcUrl, String usuario, String senha) {
    }

    static ConexaoBanco converter(String url) {
        if (url.startsWith("jdbc:")) {
            return new ConexaoBanco(url, null, null);
        }
        if (!url.startsWith("postgres://") && !url.startsWith("postgresql://")) {
            throw new IllegalStateException("DATABASE_URL deve começar com postgresql://, postgres:// ou jdbc:");
        }

        URI uri = URI.create(url);
        String usuario = null;
        String senha = null;
        if (uri.getRawUserInfo() != null) {
            String[] partes = uri.getRawUserInfo().split(":", 2);
            usuario = decodificar(partes[0]);
            senha = partes.length > 1 ? decodificar(partes[1]) : null;
        }

        int porta = uri.getPort() == -1 ? 5432 : uri.getPort();
        String banco = uri.getRawPath() == null || uri.getRawPath().isBlank() ? "/postgres" : uri.getRawPath();

        StringBuilder jdbc = new StringBuilder("jdbc:postgresql://")
                .append(uri.getHost()).append(':').append(porta).append(banco);

        if (uri.getRawQuery() != null && !uri.getRawQuery().isBlank()) {
            // O driver JDBC chama "channel_binding" de "channelBinding".
            jdbc.append('?').append(uri.getRawQuery().replace("channel_binding=", "channelBinding="));
        }
        return new ConexaoBanco(jdbc.toString(), usuario, senha);
    }

    private static String decodificar(String valor) {
        // Em URL, "+" no usuário/senha é literal (o URLDecoder trocaria por espaço).
        return URLDecoder.decode(valor.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
