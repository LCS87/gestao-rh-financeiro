package br.com.callcenter.modulorh.application;

import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Política de retenção LGPD para ex-funcionários.
 *
 * <p>Após o prazo parametrizado (default 5 anos da demissão), os dados pessoais
 * são anonimizados preservando o registro trabalhista anonimizado (datas,
 * status e vínculos organizacionais). A rotina é opt-in
 * ({@code app.lgpd.retencao.habilitada}) até validação jurídica do prazo e dos
 * campos abrangidos pela empresa.</p>
 */
@Service
@Slf4j
public class LgpdRetencaoService {

    private final FuncionarioRepository funcionarioRepository;
    private final int anosRetencao;
    private final boolean habilitada;

    public LgpdRetencaoService(
            FuncionarioRepository funcionarioRepository,
            @Value("${app.lgpd.retencao.anos:5}") int anosRetencao,
            @Value("${app.lgpd.retencao.habilitada:false}") boolean habilitada) {
        this.funcionarioRepository = funcionarioRepository;
        this.anosRetencao = anosRetencao;
        this.habilitada = habilitada;
    }

    @Scheduled(cron = "${app.lgpd.retencao.cron:0 30 2 * * *}", zone = "America/Sao_Paulo")
    public void executarAgendado() {
        if (!habilitada) {
            return;
        }
        int anonimizados = executarRetencao();
        log.info("Retenção LGPD executada: {} cadastro(s) de ex-funcionário(s) anonimizado(s)", anonimizados);
    }

    @Transactional
    public int executarRetencao() {
        if (!habilitada || anosRetencao <= 0) {
            return 0;
        }
        LocalDate limite = LocalDate.now().minusYears(anosRetencao);
        List<Funcionario> elegiveis = funcionarioRepository
                .findByDataDemissaoBeforeAndAnonimizadoEmIsNull(limite);
        if (elegiveis.isEmpty()) {
            return 0;
        }

        LocalDate hoje = LocalDate.now();
        for (Funcionario funcionario : elegiveis) {
            anonimizar(funcionario, hoje);
        }
        funcionarioRepository.saveAll(elegiveis);
        return elegiveis.size();
    }

    private void anonimizar(Funcionario f, LocalDate hoje) {
        f.setNome("Titular anonimizado");
        f.setCpf("ANON-" + f.getId());
        f.setCpfHash(null);

        // Identificação, contato, documentos, dados bancários, saúde e terceiros
        f.setRg(null);
        f.setOrgaoEmissor(null);
        f.setDataNascimento(null);
        f.setEstadoCivil(null);
        f.setGenero(null);
        f.setNacionalidade(null);
        f.setNaturalidade(null);
        f.setNomeMae(null);
        f.setNomePai(null);
        f.setDeficiencia(null);

        f.setEmail(null);
        f.setEmailPessoal(null);
        f.setEmailCorporativo(null);
        f.setTelefone(null);
        f.setTelefoneCelular(null);
        f.setTelefoneFixo(null);
        f.setEndereco(null);
        f.setNumero(null);
        f.setComplemento(null);
        f.setBairro(null);
        f.setCidade(null);
        f.setEstado(null);
        f.setCep(null);

        f.setPis(null);
        f.setCtpsNumero(null);
        f.setCtpsSerie(null);
        f.setCtpsUf(null);
        f.setTituloEleitor(null);
        f.setTituloZona(null);
        f.setTituloSecao(null);
        f.setReservista(null);
        f.setCnh(null);
        f.setCnhCategoria(null);
        f.setEscolaridade(null);
        f.setProfissao(null);

        f.setBanco(null);
        f.setAgencia(null);
        f.setConta(null);
        f.setTipoConta(null);
        f.setChavePix(null);

        f.setSupervisor(null);
        f.setEmergenciaNome(null);
        f.setEmergenciaParentesco(null);
        f.setEmergenciaTelefone(null);
        f.setTamanhoUniforme(null);
        f.setPlanoSaude(null);
        f.setRestricaoAlimentar(null);

        f.setAnonimizadoEm(hoje);
    }
}
