package br.com.callcenter.core.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Falha o startup em producao quando credenciais/segredos obrigatorios estao
 * ausentes, curtos ou ainda usam valores de exemplo/desenvolvimento.
 *
 * <p>Os placeholders do {@code application-prod.yml} ja nao possuem fallback;
 * esta validacao cobre tambem segredos que seriam resolvidos apenas de forma
 * preguicosa (como a senha do Jasypt) e valores padrao preenchidos por engano
 * em variaveis de ambiente.</p>
 */
@Component
@Profile({"prod", "production"})
public class ProducaoConfigValidator implements InitializingBean {

    private static final int MIN_JWT_BYTES = 32;

    private static final List<String> CHAVES_OBRIGATORIAS = List.of(
            "spring.datasource.url",
            "spring.datasource.username",
            "spring.datasource.password",
            "spring.data.redis.host",
            "jwt.secret",
            "jasypt.encryptor.password",
            "app.cors.allowed-origins",
            "app.seed.default-password",
            "app.lgpd.encryption-key"
    );

    private static final Map<String, Set<String>> VALORES_PROIBIDOS = Map.of(
            "spring.datasource.password", Set.of("postgres", "changeme", "change-me", "senha", "password"),
            "jwt.secret", Set.of(
                    "your-256-bit-secret-key-change-in-production-minimum-32-characters",
                    "your-very-secure-secret",
                    "changeme",
                    "change-me"),
            "jasypt.encryptor.password", Set.of(
                    "dev-jasypt-password-not-for-production",
                    "your-jasypt-password",
                    "changeme",
                    "change-me"),
            "app.seed.default-password", Set.of("admin123", "changeme", "change-me"),
            "app.lgpd.encryption-key", Set.of(
                    "dev-lgpd-encryption-key-not-for-production-32-bytes",
                    "changeme",
                    "change-me")
    );

    private final Environment environment;

    public ProducaoConfigValidator(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void afterPropertiesSet() {
        for (String chave : CHAVES_OBRIGATORIAS) {
            String valor = obterObrigatoria(chave);
            validarValorProibido(chave, valor);
        }

        String jwtSecret = obterObrigatoria("jwt.secret");
        if (jwtSecret.getBytes(StandardCharsets.UTF_8).length < MIN_JWT_BYTES) {
            throw new IllegalStateException(
                    "Configuracao invalida em producao: jwt.secret deve ter no minimo "
                            + MIN_JWT_BYTES + " bytes");
        }

        String chaveLgpd = obterObrigatoria("app.lgpd.encryption-key");
        if (chaveLgpd.getBytes(StandardCharsets.UTF_8).length < MIN_JWT_BYTES) {
            throw new IllegalStateException(
                    "Configuracao invalida em producao: app.lgpd.encryption-key deve ter no minimo "
                            + MIN_JWT_BYTES + " bytes");
        }
    }

    private String obterObrigatoria(String chave) {
        String valor;
        try {
            valor = environment.getProperty(chave);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Configuracao obrigatoria ausente ou invalida em producao: " + chave, ex);
        }
        if (!StringUtils.hasText(valor)) {
            throw new IllegalStateException(
                    "Configuracao obrigatoria ausente ou em branco em producao: " + chave);
        }
        String valorNormalizado = valor.trim();
        if (valorNormalizado.startsWith("${") && valorNormalizado.endsWith("}")) {
            throw new IllegalStateException(
                    "Configuracao obrigatoria nao resolvida em producao: " + chave);
        }
        return valorNormalizado;
    }

    private void validarValorProibido(String chave, String valor) {
        Set<String> proibidos = VALORES_PROIBIDOS.get(chave);
        if (proibidos != null && proibidos.contains(valor.toLowerCase(Locale.ROOT))) {
            throw new IllegalStateException(
                    "Configuracao insegura em producao: " + chave
                            + " ainda usa um valor padrao/de exemplo");
        }
    }
}
