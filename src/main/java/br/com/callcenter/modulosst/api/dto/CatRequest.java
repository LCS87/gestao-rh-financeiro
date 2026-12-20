package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.TipoCat; import java.time.*; import java.util.UUID;
public record CatRequest(UUID funcionarioId, LocalDateTime dataAcidente, TipoCat tipo, Boolean houveAfastamento,
    String localAcidente, String descricao, String parteCorpoAtingida, String cidCodigo, String cidDescricao, String numeroCat, String observacoes) {}
