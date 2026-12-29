package br.com.callcenter.modulotelefonia.application;

import br.com.callcenter.core.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MirrorDbHttpClientTest {

    private HttpServer server;
    private MirrorDbProperties props;
    private MirrorDbHttpClient client;
    private final AtomicReference<String> lastQuery = new AtomicReference<>();
    private final AtomicReference<String> lastAuth = new AtomicReference<>();
    private volatile int status = 200;
    private volatile String body = "[]";

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", exchange -> {
            lastQuery.set(exchange.getRequestURI().getRawQuery());
            lastAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] out = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, out.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(out);
            }
        });
        server.start();
        props = new MirrorDbProperties();
        props.setHabilitado(true);
        props.setBaseUrl("http://localhost:" + server.getAddress().getPort() + "/");
        props.setApiKey("secret");
        props.setTimeoutMs(3000);
        client = new MirrorDbHttpClient(props, new ObjectMapper());
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private LocalDateTime ini() {
        return LocalDateTime.of(2026, 1, 1, 8, 0);
    }

    private LocalDateTime fim() {
        return LocalDateTime.of(2026, 1, 2, 18, 0);
    }

    @Test
    void desabilitadoOuSemBaseUrlLanca() {
        props.setHabilitado(false);
        assertThrows(BusinessException.class, () -> client.listarSessoes(ini(), fim()));
        props.setHabilitado(true);
        props.setBaseUrl(" ");
        assertThrows(BusinessException.class, () -> client.listarChamadas(ini(), fim()));
    }

    @Test
    void listarArrayComAuthEQueryCodificada() {
        body = "[{\"id\":1,\"agente\":\"Ana\"}]";
        List<Map<String, Object>> out = client.listarSessoes(ini(), fim());
        assertEquals(1, out.size());
        assertEquals(1, out.get(0).get("id"));
        assertEquals("Bearer secret", lastAuth.get());
        assertNotNull(lastQuery.get());
        assertTrue(lastQuery.get().contains("inicio=2026-01-01T08%3A00%3A00"));
        assertTrue(lastQuery.get().contains("fim=2026-01-02T18%3A00%3A00"));

        body = "[]";
        assertTrue(client.listarPausas(ini(), fim()).isEmpty());
        assertTrue(client.listarChamadas(ini(), fim()).isEmpty());
        assertNull(lastAuth.get() == null ? null : (lastAuth.get().startsWith("Bearer") ? null : "x"));
    }

    @Test
    void semApiKeyNaoEnviaAuthorization() {
        props.setApiKey("  ");
        body = "[]";
        client.listarSessoes(ini(), fim());
        assertNull(lastAuth.get());
        assertEquals("MIRROR_DB_API", client.nomeFonte());
    }

    @Test
    void bodyVazioRetornaListaVazia() {
        body = "   ";
        assertTrue(client.listarSessoes(ini(), fim()).isEmpty());
    }

    @Test
    void bodyObjetoComDataLista() {
        body = "{\"data\":[{\"id\":1},\"ignorar\",{\"id\":2}]}";
        List<Map<String, Object>> out = client.listarChamadas(ini(), fim());
        assertEquals(2, out.size());
        assertEquals(2, out.get(1).get("id"));

        body = "{\"data\":\"nao-lista\"}";
        assertTrue(client.listarChamadas(ini(), fim()).isEmpty());

        body = "{}";
        assertTrue(client.listarChamadas(ini(), fim()).isEmpty());
    }

    @Test
    void errosHttp() {
        status = 404;
        BusinessException e404 = assertThrows(BusinessException.class, () -> client.listarSessoes(ini(), fim()));
        assertTrue(e404.getMessage().contains("login_history"));
        status = 501;
        BusinessException e501 = assertThrows(BusinessException.class, () -> client.listarPausas(ini(), fim()));
        assertTrue(e501.getMessage().contains("work_break_history"));
        status = 500;
        BusinessException e500 = assertThrows(BusinessException.class, () -> client.listarChamadas(ini(), fim()));
        assertTrue(e500.getMessage().contains("HTTP 500"));
    }

    @Test
    void jsonInvalidoLancaBusinessException() {
        body = "{invalido";
        BusinessException e = assertThrows(BusinessException.class, () -> client.listarChamadas(ini(), fim()));
        assertTrue(e.getMessage().contains("call_history"));
    }
}
