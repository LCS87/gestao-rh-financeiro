package br.com.callcenter.core.lgpd;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

/**
 * Converte colunas String sensíveis para texto cifrado no banco (AES-GCM)
 * e de volta para texto claro no domínio.
 */
@Component
@Converter
public class LgpdStringCryptoConverter implements AttributeConverter<String, String> {

    private final LgpdCryptoService cryptoService;

    public LgpdStringCryptoConverter(LgpdCryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return cryptoService.criptografar(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return cryptoService.descriptografar(dbData);
    }
}
