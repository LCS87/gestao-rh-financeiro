package br.com.callcenter.core.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProducaoConfigValidatorTest {

    private static final String JWT_SEGURO = "chave-de-teste-com-mais-de-32-caracteres-aleatorios";

    @Test
    void aceitaConfiguracaoCompletaESegura() {
        MockEnvironment env = ambienteValido();

        new ProducaoConfigValidator(env).afterPropertiesSet();
    }

    @Test
    void rejeitaSenhaDeBancoPadraoDeDesenvolvimento() {
        MockEnvironment env = ambienteValido();
        env.setProperty("spring.datasource.password", "postgres");

        assertThatThrownBy(() -> new ProducaoConfigValidator(env).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("spring.datasource.password");
    }

    @Test
    void rejeitaJwtSecretCurto() {
        MockEnvironment env = ambienteValido();
        env.setProperty("jwt.secret", "curto-demais");

        assertThatThrownBy(() -> new ProducaoConfigValidator(env).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }

    @Test
    void rejeitaSegredoAusente() {
        MockEnvironment env = ambienteValido();
        env.getPropertySources().forEach(source -> {
            if (source instanceof org.springframework.core.env.MapPropertySource map) {
                map.getSource().remove("jasypt.encryptor.password");
            }
        });

        assertThatThrownBy(() -> new ProducaoConfigValidator(env).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("jasypt.encryptor.password");
    }

    @Test
    void rejeitaPlaceholderNaoResolvido() {
        MockEnvironment env = ambienteValido();
        env.setProperty("app.cors.allowed-origins", "${CORS_ALLOWED_ORIGINS}");

        assertThatThrownBy(() -> new ProducaoConfigValidator(env).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("app.cors.allowed-origins");
    }

    @Test
    void rejeitaSenhaDeSeedPadrao() {
        MockEnvironment env = ambienteValido();
        env.setProperty("app.seed.default-password", "admin123");

        assertThatThrownBy(() -> new ProducaoConfigValidator(env).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("app.seed.default-password");
    }

    @Test
    void perfilProdNaoPossuiFallbacksDeCredenciaisENaoHabilitaLogsSensiveis() throws IOException {
        List<PropertySource<?>> sources = new YamlPropertySourceLoader()
                .load("application-prod", new ClassPathResource("application-prod.yml"));

        assertThat(sources).hasSize(1);
        PropertySource<?> prod = sources.get(0);
        assertThat(prod.getProperty("spring.datasource.username")).isEqualTo("${DB_USERNAME}");
        assertThat(prod.getProperty("spring.datasource.password")).isEqualTo("${DB_PASSWORD}");
        assertThat(prod.getProperty("jwt.secret")).isEqualTo("${JWT_SECRET}");
        assertThat(prod.getProperty("jasypt.encryptor.password")).isEqualTo("${JASYPT_PASSWORD}");
        assertThat(prod.getProperty("app.seed.default-password")).isEqualTo("${SEED_DEFAULT_PASSWORD}");
        assertThat(prod.getProperty("app.lgpd.encryption-key")).isEqualTo("${LGPD_ENCRYPTION_KEY}");
        assertThat(prod.getProperty("logging.level.org.hibernate.SQL")).isEqualTo("WARN");
        assertThat(prod.getProperty("logging.level.org.hibernate.type.descriptor.sql.BasicBinder"))
                .isEqualTo("WARN");
    }

    private MockEnvironment ambienteValido() {
        MockEnvironment env = new MockEnvironment();
        env.setProperty("spring.datasource.url", "jdbc:postgresql://postgres:5432/gestao_rh");
        env.setProperty("spring.datasource.username", "gestao_rh");
        env.setProperty("spring.datasource.password", "senha-forte-de-teste-123");
        env.setProperty("spring.data.redis.host", "redis");
        env.setProperty("jwt.secret", JWT_SEGURO);
        env.setProperty("jasypt.encryptor.password", "jasypt-forte-de-teste-123");
        env.setProperty("app.cors.allowed-origins", "https://rh.exemplo.com.br");
        env.setProperty("app.seed.default-password", "seed-forte-de-teste-123");
        env.setProperty("app.lgpd.encryption-key", "chave-lgpd-de-teste-com-mais-de-32-bytes");
        return env;
    }
}
