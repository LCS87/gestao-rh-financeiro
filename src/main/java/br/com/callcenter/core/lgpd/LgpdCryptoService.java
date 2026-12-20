package br.com.callcenter.core.lgpd;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

/**
 * Criptografia de colunas sensíveis (LGPD) com AES-256-GCM e blind index
 * HMAC-SHA256 para buscas exatas (CPF).
 *
 * <p>Formato do texto cifrado: {@code ENCv1:<base64url(iv || ciphertext+tag)>}.
 * Valores sem o prefixo são tratados como legado em texto claro na leitura,
 * permitindo migração gradual sem indisponibilidade.</p>
 */
@Component
public class LgpdCryptoService {

    public static final String PREFIXO = "ENCv1:";
    private static final String ALGORITMO_AES = "AES/GCM/NoPadding";
    private static final String ALGORITMO_HMAC = "HmacSHA256";
    private static final int TAMANHO_IV_BYTES = 12;
    private static final int TAMANHO_TAG_BITS = 128;
    private static final int MIN_CHAVES_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SecretKeySpec chaveAes;
    private final SecretKeySpec chaveBlindIndex;

    public LgpdCryptoService(@Value("${app.lgpd.encryption-key}") String chave) {
        if (chave == null || chave.getBytes(StandardCharsets.UTF_8).length < MIN_CHAVES_BYTES) {
            throw new IllegalArgumentException(
                    "app.lgpd.encryption-key deve ter no mínimo " + MIN_CHAVES_BYTES + " bytes");
        }
        byte[] material = chave.getBytes(StandardCharsets.UTF_8);
        this.chaveAes = new SecretKeySpec(sha256(material), "AES");
        this.chaveBlindIndex = new SecretKeySpec(hmacSha256(material, "lgpd-blind-index:v1"), ALGORITMO_HMAC);
    }

    public boolean isCriptografado(String valor) {
        return valor != null && valor.startsWith(PREFIXO);
    }

    /**
     * Criptografa um valor em texto claro. Valores nulos permanecem nulos e
     * valores já cifrados são devolvidos sem reencriptação.
     */
    public String criptografar(String textoClaro) {
        if (textoClaro == null || isCriptografado(textoClaro)) {
            return textoClaro;
        }
        try {
            byte[] iv = new byte[TAMANHO_IV_BYTES];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGORITMO_AES);
            cipher.init(Cipher.ENCRYPT_MODE, chaveAes, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));
            byte[] cifrado = cipher.doFinal(textoClaro.getBytes(StandardCharsets.UTF_8));

            byte[] pacote = new byte[iv.length + cifrado.length];
            System.arraycopy(iv, 0, pacote, 0, iv.length);
            System.arraycopy(cifrado, 0, pacote, iv.length, cifrado.length);
            return PREFIXO + Base64.getUrlEncoder().withoutPadding().encodeToString(pacote);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Falha ao criptografar dado sensível", ex);
        }
    }

    /**
     * Descriptografa um valor. Valores sem prefixo são considerados legado em
     * texto claro e devolvidos como estão.
     */
    public String descriptografar(String valorArmazenado) {
        if (valorArmazenado == null || !isCriptografado(valorArmazenado)) {
            return valorArmazenado;
        }
        try {
            byte[] pacote = Base64.getUrlDecoder().decode(valorArmazenado.substring(PREFIXO.length()));
            if (pacote.length <= TAMANHO_IV_BYTES) {
                throw new IllegalStateException("Dado protegido inválido");
            }
            byte[] iv = new byte[TAMANHO_IV_BYTES];
            System.arraycopy(pacote, 0, iv, 0, TAMANHO_IV_BYTES);
            byte[] cifrado = new byte[pacote.length - TAMANHO_IV_BYTES];
            System.arraycopy(pacote, TAMANHO_IV_BYTES, cifrado, 0, cifrado.length);

            Cipher cipher = Cipher.getInstance(ALGORITMO_AES);
            cipher.init(Cipher.DECRYPT_MODE, chaveAes, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));
            return new String(cipher.doFinal(cifrado), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("Falha ao descriptografar dado protegido", ex);
        }
    }

    /**
     * Blind index determinístico de CPF (somente dígitos), usado para busca e
     * unicidade sem armazenar o CPF em texto claro.
     */
    public String hashCpf(String cpf) {
        if (cpf == null) {
            return null;
        }
        String digitos = cpf.replaceAll("\\D", "");
        if (digitos.isEmpty()) {
            return null;
        }
        try {
            Mac mac = Mac.getInstance(ALGORITMO_HMAC);
            mac.init(chaveBlindIndex);
            byte[] digest = mac.doFinal(digitos.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Falha ao calcular blind index de CPF", ex);
        }
    }

    private static byte[] sha256(byte[] input) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(input);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 indisponível", ex);
        }
    }

    private static byte[] hmacSha256(byte[] chave, String contexto) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO_HMAC);
            mac.init(new SecretKeySpec(chave, ALGORITMO_HMAC));
            return mac.doFinal(contexto.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("HMAC-SHA256 indisponível", ex);
        }
    }
}
