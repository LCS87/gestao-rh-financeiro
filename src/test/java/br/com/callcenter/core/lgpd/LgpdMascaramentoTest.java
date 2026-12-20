package br.com.callcenter.core.lgpd;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LgpdMascaramentoTest {

    @Test
    void mascaraDocumentoPreservandoApenasFinal() {
        assertThat(LgpdMascaramento.documento("12345678901")).isEqualTo("***01");
        assertThat(LgpdMascaramento.documento("12.345.678-9")).isEqualTo("***-9");
        assertThat(LgpdMascaramento.documento("ab")).isEqualTo("***");
        assertThat(LgpdMascaramento.documento(null)).isNull();
        assertThat(LgpdMascaramento.documento("  ")).isEqualTo("  ");
    }

    @Test
    void mascaraContaAgenciaEChavePix() {
        assertThat(LgpdMascaramento.conta("12345-6")).isEqualTo("***45-6");
        assertThat(LgpdMascaramento.agencia("0001-2")).isEqualTo("***-2");
        assertThat(LgpdMascaramento.chavePix("maria@empresa.local")).isEqualTo("m***@empresa.local");
        assertThat(LgpdMascaramento.chavePix("12345678901")).isEqualTo("***8901");
        assertThat(LgpdMascaramento.chavePix(null)).isNull();
    }

    @Test
    void ocultaConteudoSensivelDeSaude() {
        assertThat(LgpdMascaramento.ocultar("Auditiva")).isEqualTo("***");
        assertThat(LgpdMascaramento.ocultar("")).isEmpty();
        assertThat(LgpdMascaramento.ocultar(null)).isNull();
    }
}
