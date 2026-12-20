package br.com.callcenter.modulotelefonia.application;
import br.com.callcenter.core.exception.BusinessException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor; import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.net.URI; import java.net.URLEncoder; import java.net.http.*; import java.nio.charset.StandardCharsets;
import java.time.Duration; import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter; import java.util.*;

@Component @RequiredArgsConstructor @Slf4j
public class MirrorDbHttpClient implements MirrorDbClient {
    private final MirrorDbProperties props;
    private final ObjectMapper objectMapper;
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override public List<Map<String, Object>> listarSessoes(LocalDateTime inicio, LocalDateTime fim) {
        return getLista("/login-history", inicio, fim, "login_history");
    }
    @Override public List<Map<String, Object>> listarPausas(LocalDateTime inicio, LocalDateTime fim) {
        return getLista("/work-break-history", inicio, fim, "work_break_history");
    }
    @Override public List<Map<String, Object>> listarChamadas(LocalDateTime inicio, LocalDateTime fim) {
        return getLista("/call-history", inicio, fim, "call_history");
    }
    @Override public String nomeFonte() { return "MIRROR_DB_API"; }

    private List<Map<String, Object>> getLista(String path, LocalDateTime inicio, LocalDateTime fim, String contrato) {
        if (!props.isHabilitado() || props.getBaseUrl() == null || props.getBaseUrl().isBlank()) {
            throw new BusinessException("Integracao MIRROR-DB desabilitada (app.mirror-db.habilitado/base-url).");
        }
        String base = props.getBaseUrl().endsWith("/") ? props.getBaseUrl().substring(0, props.getBaseUrl().length()-1) : props.getBaseUrl();
        String url = base + path + "?inicio=" + enc(inicio.format(ISO)) + "&fim=" + enc(fim.format(ISO));
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofMillis(props.getTimeoutMs())).GET();
            if (props.getApiKey() != null && !props.getApiKey().isBlank()) b.header("Authorization", "Bearer " + props.getApiKey());
            HttpResponse<String> resp = HttpClient.newHttpClient().send(b.build(), HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 404 || resp.statusCode() == 501) {
                throw new BusinessException("Contrato da API MIRROR-DB pendente para " + contrato + " (HTTP " + resp.statusCode() + " em " + path + ").");
            }
            if (resp.statusCode() >= 400) {
                throw new BusinessException("Falha ao consultar MIRROR-DB (" + contrato + "): HTTP " + resp.statusCode());
            }
            String body = resp.body();
            if (body == null || body.isBlank()) return List.of();
            if (body.trim().startsWith("[")) {
                return objectMapper.readValue(body, new TypeReference<List<Map<String, Object>>>() {});
            }
            Map<String, Object> map = objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {});
            Object data = map.get("data");
            if (data instanceof List<?> l) {
                List<Map<String, Object>> out = new ArrayList<>();
                for (Object o : l) if (o instanceof Map<?,?> m) out.add((Map<String,Object>) m);
                return out;
            }
            return List.of();
        } catch (BusinessException e) { throw e; }
        catch (Exception e) {
            log.warn("Erro ao consultar MIRROR-DB {}: {}", contrato, e.getMessage());
            throw new BusinessException("Erro ao consultar MIRROR-DB (" + contrato + "): " + e.getMessage());
        }
    }
    private String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
}
