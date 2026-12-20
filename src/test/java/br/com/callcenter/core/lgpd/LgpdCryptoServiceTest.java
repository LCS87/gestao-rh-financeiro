package br.com.callcenter.core.lgpd;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LgpdCryptoServiceTest {

    private static final String CHAVE = "chave-de-teste-lgpd-com-mais-de-32-bytes-aleatorios";
    private static final String OUTRA_CHAVE = "outra-chave-de-teste-lgpd-com-mais-de-32-bytes";

    private final LgpdCryptoService service = new LgpdCryptoService(CHAVE);

    @Test
    void criptografaEDescriptografaTextoPreservandoConteudo() {
        String cifrado = service.criptografar("123.456.789-01");

        assertThat(cifrado).startsWith(LgpdCryptoService.PREFIXO).doesNotContain("123.456.789-01");
        assertThat(service.isCriptografado(cifrado)).isTrue();
        assertThat(service.descriptografar(cifrado)).isEqualTo("123.456.789-01");
    }

    @Test
    void usaIvAleatorioPortantoCiphertextsSaoDiferentes() {
        String primeiro = service.criptografar("12345678901");
        String segundo = service.criptografar("12345678901");

        assertThat(primeiro).isNotEqualTo(segundo);
        assertThat(service.descriptografar(primeiro)).isEqualTo("12345678901");
        assertThat(service.descriptografar(segundo)).isEqualTo("12345678901");
    }

    @Test
    void naoReencriptaValorJaCifradoENuloPermaneceNulo() {
        String cifrado = service.criptografar("dado sensível");

        assertThat(service.criptografar(cifrado)).isEqualTo(cifrado);
        assertThat(service.criptografar(null)).isNull();
        assertThat(service.descriptografar(null)).isNull();
    }

    @Test
    void leValorLegadoSemPrefixoComoTextoClaro() {
        assertThat(service.descriptografar("12345678901")).isEqualTo("12345678901");
        assertThat(service.isCriptografado("12345678901")).isFalse();
    }

    @Test
    void falhaAoDescriptografarComChaveDiferenteOuDadoAdulterado() {
        String cifrado = service.criptografar("dado sensível");
        LgpdCryptoService outro = new LgpdCryptoService(OUTRA_CHAVE);

        assertThatThrownBy(() -> outro.descriptografar(cifrado))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("dado protegido");
        assertThatThrownBy(() -> service.descriptografar(cifrado + "x"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("dado protegido");
    }

    @Test
    void rejeitaChaveMenorQue32Bytes() {
        assertThatThrownBy(() -> new LgpdCryptoService("curta"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32 bytes");
        assertThatThrownBy(() -> new LgpdCryptoService(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blindIndexDeCpfIgnoraMascaraEDeterministico() {
        String hash = service.hashCpf("123.456.789-01");

        assertThat(hash).hasSize(64).isEqualTo(service.hashCpf("12345678901"));
        assertThat(hash).isNotEqualTo(service.hashCpf("12345678902"));
        assertThat(hash).isNotEqualTo(new LgpdCryptoService(OUTRA_CHAVE).hashCpf("12345678901"));
        assertThat(service.hashCpf(null)).isNull();
        assertThat(service.hashCpf("---")).isNull();
    }

    @Test
    void converterFazIdaEVoltaParaColuna() {
        LgpdStringCryptoConverter converter = new LgpdStringCryptoConverter(service);

        String db = converter.convertToDatabaseColumn("12345678901");

        assertThat(db).startsWith(LgpdCryptoService.PREFIXO);
        assertThat(converter.convertToEntityAttribute(db)).isEqualTo("12345678901");
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }
}
