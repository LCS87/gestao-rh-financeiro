package br.com.callcenter.core.lgpd;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Migra registros legados de funcionarios para o formato cifrado e preenche o
 * blind index de CPF ({@code cpf_hash}). Idempotente: rodar novamente sem
 * pendências não altera linhas nem gera novos ciphertexts.
 *
 * <p>Usa SQL nativo para atualizar exatamente o que está no banco, sem passar
 * pelo AttributeConverter (que já cifraria a escrita).</p>
 */
@Component
@Slf4j
public class LgpdDadosSensiveisMigracao {

    private static final List<String> COLUNAS_SENSIVEIS = List.of(
            "rg", "deficiencia", "pis", "titulo_eleitor", "cnh", "banco", "agencia",
            "conta", "chave_pix", "plano_saude", "restricao_alimentar");

    private final JdbcTemplate jdbcTemplate;
    private final LgpdCryptoService cryptoService;
    private final boolean migracaoAutomatica;

    public LgpdDadosSensiveisMigracao(
            JdbcTemplate jdbcTemplate,
            LgpdCryptoService cryptoService,
            @Value("${app.lgpd.migracao-automatica:true}") boolean migracaoAutomatica) {
        this.jdbcTemplate = jdbcTemplate;
        this.cryptoService = cryptoService;
        this.migracaoAutomatica = migracaoAutomatica;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void aoIniciar() {
        if (!migracaoAutomatica) {
            log.info("Migração automática de colunas LGPD desabilitada por configuração");
            return;
        }
        int migrados = migrarPendentes();
        if (migrados > 0) {
            log.info("Migração LGPD: {} registro(s) de funcionário criptografado(s)/indexado(s)", migrados);
        }
    }

    public int migrarPendentes() {
        List<Map<String, Object>> registros = jdbcTemplate.queryForList(
                "SELECT id, cpf, cpf_hash, " + String.join(", ", COLUNAS_SENSIVEIS)
                        + " FROM funcionarios");

        int migrados = 0;
        for (Map<String, Object> registro : registros) {
            if (atualizarSeNecessario(registro)) {
                migrados++;
            }
        }
        return migrados;
    }

    private boolean atualizarSeNecessario(Map<String, Object> registro) {
        String cpfArmazenado = texto(registro.get("cpf"));
        boolean cpfJaCifrado = cryptoService.isCriptografado(cpfArmazenado);
        String cpfClaro = cpfJaCifrado ? cryptoService.descriptografar(cpfArmazenado) : cpfArmazenado;
        String cpfNovo = cpfJaCifrado ? cpfArmazenado : cryptoService.criptografar(cpfArmazenado);
        String hashNovo = cryptoService.hashCpf(cpfClaro);
        String hashAtual = texto(registro.get("cpf_hash"));

        List<String> colunasAlteradas = new ArrayList<>();
        List<Object> parametros = new ArrayList<>();

        if (!Objects.equals(cpfArmazenado, cpfNovo)) {
            colunasAlteradas.add("cpf = ?");
            parametros.add(cpfNovo);
        }
        if (!Objects.equals(hashAtual, hashNovo)) {
            colunasAlteradas.add("cpf_hash = ?");
            parametros.add(hashNovo);
        }

        for (String coluna : COLUNAS_SENSIVEIS) {
            String atual = texto(registro.get(coluna));
            String novo = cryptoService.criptografar(atual);
            if (!Objects.equals(atual, novo)) {
                colunasAlteradas.add(coluna + " = ?");
                parametros.add(novo);
            }
        }

        if (colunasAlteradas.isEmpty()) {
            return false;
        }
        parametros.add(registro.get("id"));
        String sql = "UPDATE funcionarios SET " + String.join(", ", colunasAlteradas) + " WHERE id = ?";
        jdbcTemplate.update(sql, parametros.toArray());
        return true;
    }

    private static String texto(Object valor) {
        return valor != null ? valor.toString() : null;
    }
}
