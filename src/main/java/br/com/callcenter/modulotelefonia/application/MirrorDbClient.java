package br.com.callcenter.modulotelefonia.application;
import java.time.LocalDateTime; import java.util.List; import java.util.Map;
/** Porta de integração com MIRROR-DB. Implementação deve usar API/adaptador (nunca leitura direta do DB). */
public interface MirrorDbClient {
    /** Disponível no contrato atual? login_history depende de exposição na API do MIRROR-DB. */
    List<Map<String, Object>> listarSessoes(LocalDateTime inicio, LocalDateTime fim);
    /** Disponível no contrato atual? work_break_history depende de exposição na API do MIRROR-DB. */
    List<Map<String, Object>> listarPausas(LocalDateTime inicio, LocalDateTime fim);
    /** Chamadas/call_history - usar endpoint disponível quando contrato confirmar. */
    List<Map<String, Object>> listarChamadas(LocalDateTime inicio, LocalDateTime fim);
    String nomeFonte();
}
