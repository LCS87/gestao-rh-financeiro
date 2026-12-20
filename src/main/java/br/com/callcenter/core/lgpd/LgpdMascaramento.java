package br.com.callcenter.core.lgpd;

import org.springframework.util.StringUtils;

/**
 * Mascaramento de dados pessoais em respostas para perfis sem necessidade de
 * acesso integral (LGPD - minimização de dados).
 */
public final class LgpdMascaramento {

    private LgpdMascaramento() {
    }

    public static String documento(String valor) {
        return manterFinal(valor, 2);
    }

    public static String conta(String valor) {
        return manterFinal(valor, 4);
    }

    public static String agencia(String valor) {
        return manterFinal(valor, 2);
    }

    public static String chavePix(String valor) {
        if (!StringUtils.hasText(valor)) {
            return valor;
        }
        String limpo = valor.trim();
        int arroba = limpo.indexOf('@');
        if (arroba > 0) {
            String dominio = limpo.substring(arroba);
            return limpo.charAt(0) + "***" + dominio;
        }
        return manterFinal(limpo, 4);
    }

    public static String ocultar(String valor) {
        return StringUtils.hasText(valor) ? "***" : valor;
    }

    private static String manterFinal(String valor, int caracteresVisiveis) {
        if (!StringUtils.hasText(valor)) {
            return valor;
        }
        String limpo = valor.trim();
        if (limpo.length() <= caracteresVisiveis) {
            return "***";
        }
        int inicioVisivel = limpo.length() - caracteresVisiveis;
        return "***" + limpo.substring(inicioVisivel);
    }
}
