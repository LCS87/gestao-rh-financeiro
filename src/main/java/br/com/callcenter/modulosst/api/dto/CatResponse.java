package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.*; import java.time.*; import java.util.UUID;
public record CatResponse(UUID id, UUID funcionarioId, LocalDateTime dataAcidente, TipoCat tipo, Boolean houveAfastamento,
    String localAcidente, String descricao, String parteCorpoAtingida, String cidCodigo, String cidDescricao, String numeroCat, String observacoes) {
    public static CatResponse from(CatRegistro c){ return new CatResponse(c.getId(),c.getFuncionarioId(),c.getDataAcidente(),c.getTipo(),c.getHouveAfastamento(),c.getLocalAcidente(),c.getDescricao(),c.getParteCorpoAtingida(),c.getCidCodigo(),c.getCidDescricao(),c.getNumeroCat(),c.getObservacoes()); }
}
