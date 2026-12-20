package br.com.callcenter.core.config;

import br.com.callcenter.core.security.Role;
import br.com.callcenter.core.security.Usuario;
import br.com.callcenter.core.security.UsuarioRepository;
import br.com.callcenter.core.repository.ParametroSistemaRepository;
import br.com.callcenter.core.domain.entity.ParametroSistema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.util.StringUtils;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    /**
     * Senha padrao do seed. Em producao, defina SEED_DEFAULT_PASSWORD obrigatoriamente
     * (ou use as senhas especificas por papel) — o app recusa defaults em prod.
     */
    @Value("${app.seed.default-password:#{null}}")
    private String seedDefaultPassword;

    @Value("${app.seed.rh-password:#{null}}")
    private String seedRhPassword;

    @Value("${app.seed.financeiro-password:#{null}}")
    private String seedFinanceiroPassword;

    private final Environment environment;

    public DataInitializer(Environment environment) {
        this.environment = environment;
    }

    @Bean
    public CommandLineRunner createDefaultUsers(UsuarioRepository usuarioRepository,
                                                PasswordEncoder passwordEncoder,
                                                DepartamentoSeedPort departamentoSeedPort,
                                                ParametroSistemaRepository parametroRepository) {
        return args -> {
            // 0. Inicializar Parâmetros do Sistema (Chaves Padrões)
            if (parametroRepository.count() == 0) {
                // Tema
                ParametroSistema theme = new ParametroSistema();
                theme.setChave("theme");
                theme.setValor("Dark Mode (Padrão)");
                theme.setDescricao("Tema padrão do sistema");
                parametroRepository.save(theme);

                // Meta Global
                ParametroSistema globalGoal = new ParametroSistema();
                globalGoal.setChave("globalGoal");
                globalGoal.setValor("150000");
                globalGoal.setDescricao("Meta de Vendas Diária Global");
                parametroRepository.save(globalGoal);
                
                // Allow Late Sales
                ParametroSistema lateSales = new ParametroSistema();
                lateSales.setChave("allowLateSales");
                lateSales.setValor("false");
                lateSales.setDescricao("Permitir Vendas Retroativas");
                parametroRepository.save(lateSales);
                
                log.info("Parâmetros do sistema iniciais criados");
            }

            // 1. Criar Departamentos Predefinidos (porta implementada por modulorh)
            departamentoSeedPort.semearDepartamentosPadrao();

            // 2. Senha do seed: default apenas em dev; obrigatoria em producao
            if (isProducao() && !StringUtils.hasText(seedDefaultPassword)) {
                throw new IllegalStateException(
                    "Em producao e obrigatorio definir app.seed.default-password (SEED_DEFAULT_PASSWORD). "
                    + "Seed com senha padrao 'admin123' nao e permitido.");
            }
            String defaultPassword = StringUtils.hasText(seedDefaultPassword)
                    ? seedDefaultPassword : "admin123";

            // 3. Criar TI (Controle Total)
            seedUser(usuarioRepository, passwordEncoder, "ti", Role.ROLE_TI, defaultPassword);

            // 4. Criar Admins
            seedUser(usuarioRepository, passwordEncoder, "admin", Role.ROLE_ADMIN, defaultPassword);
            seedUser(usuarioRepository, passwordEncoder, "admin2", Role.ROLE_ADMIN, defaultPassword);

            // 5. Criar Supervisor
            seedUser(usuarioRepository, passwordEncoder, "supervisor", Role.ROLE_SUPERVISOR, defaultPassword);

            // 6. Papeis de negocio RH e FINANCEIRO (faltavam no seed original)
            seedUser(usuarioRepository, passwordEncoder, "rh", Role.ROLE_RH,
                    StringUtils.hasText(seedRhPassword) ? seedRhPassword : defaultPassword);
            seedUser(usuarioRepository, passwordEncoder, "financeiro", Role.ROLE_FINANCEIRO,
                    StringUtils.hasText(seedFinanceiroPassword) ? seedFinanceiroPassword : defaultPassword);

            // 7. Criar Usuarios Comuns
            for (int i = 1; i <= 7; i++) {
                seedUser(usuarioRepository, passwordEncoder, "user" + i, Role.ROLE_VISUALIZADOR, defaultPassword);
            }
        };
    }

    private void seedUser(UsuarioRepository repository, PasswordEncoder encoder, String username, Role role, String password) {
        repository.findByUsername(username).ifPresentOrElse(
            user -> {
                boolean changed = false;
                if (user.getRole() != role) {
                    user.setRole(role);
                    changed = true;
                }
                // Em dev, reseta a senha para garantir acesso; em producao nunca reseta senhas existentes
                if (!isProducao()) {
                    user.setPassword(encoder.encode(password));
                    changed = true;
                }
                
                if (changed) {
                    repository.save(user);
                    log.info("Usuário '{}' atualizado (Role: {})", username, role);
                }
            },
            () -> {
                Usuario user = Usuario.builder()
                        .username(username)
                        .password(encoder.encode(password))
                        .role(role)
                        .enabled(true)
                        .build();
                repository.save(user);
                log.info("Usuário '{}' criado com role {}", username, role);
            }
        );
    }

    private boolean isProducao() {
        return environment.acceptsProfiles(Profiles.of("prod", "production"));
    }
}
