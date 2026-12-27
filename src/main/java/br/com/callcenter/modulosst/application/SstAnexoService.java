package br.com.callcenter.modulosst.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulosst.api.dto.SstAnexoResponse;
import br.com.callcenter.modulosst.domain.entity.SstAnexo;
import br.com.callcenter.modulosst.domain.repository.AtestadoMedicoRepository;
import br.com.callcenter.modulosst.domain.repository.ExameAsoRepository;
import br.com.callcenter.modulosst.domain.repository.SstAnexoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SstAnexoService {

    private final SstAnexoRepository anexoRepository;
    private final ExameAsoRepository asoRepository;
    private final AtestadoMedicoRepository atestadoRepository;

    @Value("${app.documentos.diretorio:./documentos}")
    private String diretorioBase;

    @Transactional
    public SstAnexoResponse upload(String referenciaTipo, UUID referenciaId, UUID funcionarioId, MultipartFile arquivo, String observacoes, UUID uploadedBy) {
        String tipo = normalizarTipo(referenciaTipo);
        validarReferencia(tipo, referenciaId);
        if (arquivo == null || arquivo.isEmpty()) throw new BusinessException("Arquivo obrigatorio");
        try {
            Path dir = Paths.get(diretorioBase, "sst", tipo.toLowerCase(java.util.Locale.ROOT), referenciaId.toString());
            Files.createDirectories(dir);
            String nomeSeguro = (arquivo.getOriginalFilename() == null ? "anexo" : arquivo.getOriginalFilename()).replaceAll("[^a-zA-Z0-9._-]", "_");
            String nomeArquivo = UUID.randomUUID() + "_" + nomeSeguro;
            Path destino = dir.resolve(nomeArquivo);
            Files.copy(arquivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            SstAnexo anexo = SstAnexo.builder()
                    .referenciaTipo(tipo)
                    .referenciaId(referenciaId)
                    .funcionarioId(funcionarioId)
                    .nomeArquivo(arquivo.getOriginalFilename())
                    .caminhoArquivo(destino.toString())
                    .tipoMime(arquivo.getContentType())
                    .tamanhoBytes(arquivo.getSize())
                    .uploadedBy(uploadedBy)
                    .observacoes(observacoes)
                    .build();
            return SstAnexoResponse.from(anexoRepository.save(anexo));
        } catch (IOException e) {
            throw new BusinessException("Erro ao salvar anexo SST: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<SstAnexoResponse> listar(String referenciaTipo, UUID referenciaId) {
        return anexoRepository.findByReferenciaTipoAndReferenciaIdOrderByCreatedAtDesc(normalizarTipo(referenciaTipo), referenciaId)
                .stream().map(SstAnexoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SstAnexo buscarEntidade(UUID id) {
        return anexoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Anexo SST nao encontrado"));
    }

    @Transactional(readOnly = true)
    public byte[] download(UUID id) {
        SstAnexo anexo = buscarEntidade(id);
        try {
            Path p = Paths.get(anexo.getCaminhoArquivo());
            if (!Files.exists(p)) throw new ResourceNotFoundException("Arquivo fisico nao encontrado");
            return Files.readAllBytes(p);
        } catch (IOException e) {
            throw new BusinessException("Erro ao ler anexo SST: " + e.getMessage());
        }
    }

    private void validarReferencia(String tipo, UUID referenciaId) {
        if (referenciaId == null) throw new BusinessException("referenciaId obrigatorio");
        if ("ASO".equals(tipo)) {
            asoRepository.findById(referenciaId).orElseThrow(() -> new ResourceNotFoundException("ASO nao encontrado"));
        } else if ("ATESTADO".equals(tipo)) {
            atestadoRepository.findById(referenciaId).orElseThrow(() -> new ResourceNotFoundException("Atestado nao encontrado"));
        } else {
            throw new BusinessException("Tipo de referencia SST invalido (use ASO ou ATESTADO)");
        }
    }

    private String normalizarTipo(String tipo) {
        if (tipo == null) throw new BusinessException("referenciaTipo obrigatorio");
        return tipo.trim().toUpperCase(java.util.Locale.ROOT);
    }
}
