package br.com.callcenter.modulotelefonia.application;
import lombok.Getter; import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
@Component @ConfigurationProperties(prefix = "app.mirror-db") @Getter @Setter
public class MirrorDbProperties {
    /** Base URL da API do MIRROR-DB (ex.: http://localhost:3001). Vazio desabilita sync. */
    private String baseUrl;
    /** Token/API key, se exigido pelo contrato do MIRROR-DB. */
    private String apiKey;
    /** Timeout em ms. */
    private int timeoutMs = 5000;
    private boolean habilitado = false;
}
