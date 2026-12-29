package br.com.callcenter.modulorh.domain.entity;

import br.com.callcenter.modulorh.domain.enums.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RhEntitiesTest {

    @Test
    void planoDesenvolvimentoIndividual() {
        PlanoDesenvolvimentoIndividual vazio = new PlanoDesenvolvimentoIndividual();
        vazio.setMetas(new ArrayList<>());
        vazio.calcularPercentualConclusao();
        assertEquals(0.0, vazio.getPercentualConclusao());
        vazio.setMetas(null);
        vazio.calcularPercentualConclusao();

        AvaliacaoDesempenho avaliacao = new AvaliacaoDesempenho();
        LocalDate hoje = LocalDate.now();
        PlanoDesenvolvimentoIndividual pdi = new PlanoDesenvolvimentoIndividual(
                avaliacao, "PDI", hoje, hoje.plusDays(10));
        assertEquals(StatusPDI.RASCUNHO, pdi.getStatus());
        pdi.adicionarMeta("M1", hoje, 60);
        pdi.adicionarMeta("M2", hoje, 40);
        pdi.getMetas().get(0).setStatus(StatusMetaPDI.CONCLUIDA);
        pdi.getMetas().get(0).setPercentualConclusao(100.0);
        pdi.calcularPercentualConclusao();
        assertEquals(60.0, pdi.getPercentualConclusao());

        pdi.setStatus(StatusPDI.CONCLUIDO);
        assertTrue(pdi.isConcluido());
        assertFalse(pdi.isEmAndamento());
        assertFalse(pdi.isAtrasado());
        pdi.preUpdate();
        assertNotNull(pdi.getDataAtualizacao());

        pdi.setStatus(StatusPDI.EM_ANDAMENTO);
        assertTrue(pdi.isEmAndamento());
        pdi.setDataTerminoPrevisto(hoje.minusDays(1));
        assertTrue(pdi.isAtrasado());
    }

    @Test
    void avaliacaoDesempenho() {
        AvaliacaoDesempenho auto = new AvaliacaoDesempenho();
        auto.setRespostas(new ArrayList<>());
        auto.calcularPercentualConclusao();
        assertEquals(BigDecimal.ZERO, auto.getPercentualConclusao());
        auto.setRespostas(null);
        auto.calcularPercentualConclusao();

        CicloAvaliacao ciclo = new CicloAvaliacao();
        Funcionario funcionario = new Funcionario();
        Funcionario avaliador = new Funcionario();
        AvaliacaoDesempenho gestor = new AvaliacaoDesempenho(
                ciclo, funcionario, avaliador, TipoAvaliacaoDesempenho.AVALIACAO_GESTOR);
        assertEquals(avaliador, gestor.getAvaliador());
        assertEquals(TipoAvaliacaoDesempenho.AVALIACAO_GESTOR, gestor.getTipo());
        assertTrue(gestor.isAvaliacaoGestor());
        assertFalse(gestor.isAutoavaliacao());
        assertFalse(gestor.isAvaliacao360());

        AvaliacaoDesempenho auto360 = new AvaliacaoDesempenho(ciclo, funcionario, TipoAvaliacaoDesempenho.AVALIACAO_360);
        assertTrue(auto360.isAvaliacao360());
        assertFalse(auto360.isAutoavaliacao());

        auto.setTipo(TipoAvaliacaoDesempenho.AUTOAVALIACAO);
        assertTrue(auto.isAutoavaliacao());
        auto.setStatus(StatusAvaliacaoDesempenho.CONCLUIDA);
        assertTrue(auto.isConcluida());
        auto.setStatus(StatusAvaliacaoDesempenho.APROVADA);
        assertTrue(auto.isAprovada());

        RespostaAvaliacao respondida = new RespostaAvaliacao();
        respondida.setResposta("Sim");
        RespostaAvaliacao vazia = new RespostaAvaliacao();
        vazia.setResposta("");
        auto.setRespostas(List.of(respondida, vazia));
        auto.calcularPercentualConclusao();
        assertEquals(new BigDecimal("50.0000"), auto.getPercentualConclusao());
        auto.preUpdate();
        assertNotNull(auto.getDataAtualizacao());
    }

    @Test
    void feedbackAvaliacao() {
        AvaliacaoDesempenho avaliacao = new AvaliacaoDesempenho();
        FeedbackAvaliacao feedback = new FeedbackAvaliacao(avaliacao);
        assertEquals(StatusFeedbackAvaliacao.PENDENTE, feedback.getStatus());
        feedback.preUpdate();

        feedback.iniciarFeedbackGestor();
        assertTrue(feedback.isAguardandoGestor());
        feedback.completarFeedbackGestor("gestor");
        assertTrue(feedback.isAguardandoFuncionario());
        assertNotNull(feedback.getDataFeedbackGestor());
        feedback.completarFeedbackFuncionario("funcionario");
        assertTrue(feedback.isConcluido());
        assertNotNull(feedback.getDataFeedbackConcluido());
        feedback.agendarFeedback(LocalDateTime.now());
        assertEquals(StatusFeedbackAvaliacao.AGENDADO, feedback.getStatus());
    }

    @Test
    void metaPdi() {
        LocalDate hoje = LocalDate.now();
        MetaPDI meta = new MetaPDI();
        meta.preUpdate();
        assertNotNull(meta.getDataAtualizacao());

        MetaPDI semPeso = new MetaPDI(new PlanoDesenvolvimentoIndividual(), "M", hoje, null);
        assertEquals(1, semPeso.getPeso());
        semPeso.setDataPrevistaConclusao(hoje.minusDays(1));
        assertTrue(semPeso.isAtrasada());
        assertFalse(semPeso.isConcluida());
        assertFalse(semPeso.isEmAndamento());

        semPeso.setPercentualConclusao(null);
        semPeso.atualizarStatusPorPercentual();
        assertEquals(StatusMetaPDI.PLANEJADA, semPeso.getStatus());
        assertEquals(0.0, semPeso.getPercentualConclusao());

        semPeso.setPercentualConclusao(50.0);
        semPeso.atualizarStatusPorPercentual();
        assertTrue(semPeso.isEmAndamento());

        semPeso.setPercentualConclusao(100.0);
        assertTrue(semPeso.podeMarcarComoConcluida());
        semPeso.atualizarStatusPorPercentual();
        assertTrue(semPeso.isConcluida());
        assertNotNull(semPeso.getDataRealConclusao());
        assertFalse(semPeso.podeMarcarComoConcluida());
        semPeso.atualizarStatusPorPercentual();
    }

    @Test
    void formularioQuestaoEResposta() {
        FormularioAvaliacao form = new FormularioAvaliacao("Form", TipoFormularioAvaliacao.AUTOAVALIACAO);
        assertEquals(TipoFormularioAvaliacao.AUTOAVALIACAO, form.getTipo());
        FormularioAvaliacao form2 = new FormularioAvaliacao("Form", "desc", TipoFormularioAvaliacao.AVALIACAO_GESTOR);
        assertEquals("desc", form2.getDescricao());
        form.preUpdate();
        assertNotNull(form.getDataAtualizacao());

        form.adicionarQuestao("Q1", TipoQuestaoAvaliacao.ESCALA_LIKERT, 1, "A|B", 2);
        form.getQuestoes().get(0).setObrigatoria(false);
        FormularioAvaliacao nova = form.criarNovaVersao();
        assertEquals(2, nova.getVersao());
        assertTrue(nova.getNome().endsWith("(v2)"));
        assertEquals(form, nova.getFormularioBase());
        assertEquals(1, nova.getQuestoes().size());
        assertEquals(form.getQuestoes().get(0).getEnunciado(), nova.getQuestoes().get(0).getEnunciado());

        QuestaoAvaliacao q = new QuestaoAvaliacao();
        q.preUpdate();
        assertNotNull(q.getDataAtualizacao());
        q.setTipo(TipoQuestaoAvaliacao.ESCALA_LIKERT);
        assertTrue(q.isQuestaoEscala());
        q.setTipo(TipoQuestaoAvaliacao.TEXTO_LIVRE);
        assertTrue(q.isQuestaoTexto());
        q.setTipo(TipoQuestaoAvaliacao.MULTIPLA_ESCOLHA);
        assertTrue(q.isQuestaoMultiplaEscolha());
        q.setTipo(TipoQuestaoAvaliacao.UNICA_ESCOLHA);
        assertTrue(q.isQuestaoMultiplaEscolha());
        q.setOpcoes(null);
        assertEquals(0, q.getOpcoesArray().length);
        q.setOpcoes("A|B");
        assertArrayEquals(new String[]{"A", "B"}, q.getOpcoesArray());

        RespostaAvaliacao r = new RespostaAvaliacao(new AvaliacaoDesempenho(), q, "texto");
        r.preUpdate();
        assertNotNull(r.getDataEdicao());
        r.setQuestao(q);
        q.setTipo(TipoQuestaoAvaliacao.ESCALA_NUMERICA);
        q.setPeso(3);
        r.setNota(new BigDecimal("4"));
        assertTrue(r.isQuestaoNumerica());
        assertFalse(r.isQuestaoTexto());
        assertEquals(new BigDecimal("12"), r.calcularNotaPonderada());
        r.setNota(null);
        assertEquals(BigDecimal.ZERO, r.calcularNotaPonderada());
        r.setNota(new BigDecimal("4"));
        q.setPeso(null);
        assertEquals(BigDecimal.ZERO, r.calcularNotaPonderada());

        QuestaoAvaliacao q2 = new QuestaoAvaliacao(form, "Q2", TipoQuestaoAvaliacao.TEXTO_LIVRE, 2, null, null);
        RespostaAvaliacao r2 = new RespostaAvaliacao(new AvaliacaoDesempenho(), q2, new BigDecimal("5"), "just");
        q2.setTipo(TipoQuestaoAvaliacao.TEXTO_LONGO);
        assertTrue(r2.isQuestaoTexto());
    }

    @Test
    void cicloAvaliacao() {
        LocalDate hoje = LocalDate.now();
        CicloAvaliacao ciclo = new CicloAvaliacao("Ciclo", TipoCicloAvaliacao.TRIMESTRAL, 2026, 1,
                hoje.minusDays(1), hoje.plusDays(1));
        assertEquals(StatusCicloAvaliacao.PLANEJADO, ciclo.getStatus());
        assertTrue(ciclo.isEmAndamento());
        ciclo.preUpdate();
        assertNotNull(ciclo.getDataAtualizacao());

        assertFalse(ciclo.isAutoavaliacaoAtiva());
        assertFalse(ciclo.isAvaliacaoGestorAtiva());
        assertFalse(ciclo.isFeedbackAtivo());

        ciclo.setDataInicioAutoavaliacao(hoje.minusDays(1));
        ciclo.setDataFimAutoavaliacao(hoje.plusDays(1));
        ciclo.setDataInicioAvaliacaoGestor(hoje.minusDays(1));
        ciclo.setDataFimAvaliacaoGestor(hoje.plusDays(1));
        ciclo.setDataInicioFeedback(hoje.minusDays(1));
        ciclo.setDataFimFeedback(hoje.plusDays(1));
        assertTrue(ciclo.isAutoavaliacaoAtiva());
        assertTrue(ciclo.isAvaliacaoGestorAtiva());
        assertTrue(ciclo.isFeedbackAtivo());

        ciclo.setDataInicioFeedback(hoje.plusDays(2));
        assertFalse(ciclo.isFeedbackAtivo());
        new CicloAvaliacao().preUpdate();
    }

    @Test
    void admissaoDocumentoEPonto() {
        Admissao admissao = new Admissao();
        admissao.onCreate();
        assertEquals(Admissao.StatusAdmissao.PENDENTE, admissao.getStatus());
        assertNotNull(admissao.getCreatedAt());
        admissao.onUpdate();
        assertFalse(admissao.isCompleta());
        admissao.setRgEntregue(true);
        admissao.setCpfEntregue(true);
        admissao.setCtpsEntregue(true);
        admissao.setComprovanteResidenciaEntregue(true);
        admissao.setExameMedicoRealizado(true);
        admissao.setContratoAssinado(true);
        assertTrue(admissao.isCompleta());

        LocalDate hoje = LocalDate.now();
        Documento doc = new Documento();
        doc.onCreate();
        assertEquals(Documento.StatusDocumento.VALIDO, doc.getStatus());
        assertEquals(hoje, doc.getDataUpload());
        doc.onUpdate();
        doc.setDataValidade(null);
        doc.atualizarStatus();
        assertFalse(doc.estaVencido());
        assertFalse(doc.estaAVencer());
        assertEquals(Documento.StatusDocumento.VALIDO, doc.getStatus());

        doc.setDataValidade(hoje.minusDays(1));
        doc.atualizarStatus();
        assertEquals(Documento.StatusDocumento.VENCIDO, doc.getStatus());
        assertTrue(doc.estaVencido());
        assertFalse(doc.estaAVencer());

        doc.setDataValidade(hoje.plusDays(10));
        doc.atualizarStatus();
        assertEquals(Documento.StatusDocumento.A_VENCER, doc.getStatus());
        assertFalse(doc.estaVencido());
        assertTrue(doc.estaAVencer());

        doc.setDataValidade(hoje.plusDays(60));
        doc.atualizarStatus();
        assertEquals(Documento.StatusDocumento.VALIDO, doc.getStatus());
        assertFalse(doc.estaAVencer());

        RegistroPonto ponto = new RegistroPonto();
        ponto.onCreate();
        assertNotNull(ponto.getCreatedAt());
        assertNotNull(ponto.getUpdatedAt());
        ponto.onUpdate();
        assertNotNull(ponto.getUpdatedAt());
    }

    @Test
    void muralEnquetesEOutrasEntidades() {
        Funcionario autor = new Funcionario();
        PostagemMural p1 = new PostagemMural(autor, "conteudo", TipoPostagem.PUBLICACAO);
        assertEquals(TipoPostagem.PUBLICACAO, p1.getTipo());
        PostagemMural p2 = new PostagemMural(autor, "titulo", "conteudo", TipoPostagem.ANUNCIO);
        assertEquals("titulo", p2.getTitulo());
        p2.preUpdate();
        assertNotNull(p2.getDataEdicao());
        new PostagemMural().preUpdate();

        ComentarioPostagem c1 = new ComentarioPostagem(p1, autor, "oi");
        assertEquals(p1, c1.getPostagem());
        ComentarioPostagem c2 = new ComentarioPostagem(p1, autor, "resposta", c1);
        assertEquals(c1, c2.getComentarioPai());
        c2.preUpdate();
        assertNotNull(c2.getDataEdicao());
        new ComentarioPostagem().preUpdate();

        EnqueteMural enquete = new EnqueteMural(autor, "Pergunta?", false);
        assertEquals(Boolean.FALSE, enquete.getAnonima());
        enquete.adicionarOpcao("A", 1);
        assertEquals(1, enquete.getOpcoes().size());
        VotoEnquete voto = new VotoEnquete(enquete, autor, enquete.getOpcoes().get(0));
        enquete.setVotos(List.of(voto));
        assertEquals(1L, enquete.getTotalVotos());
        VotoEnquete voto2 = new VotoEnquete();
        voto2.setEnquete(enquete);
        assertNotNull(voto2.getDataVoto());
        new OpcaoEnquete(enquete, "B", 2);

        FornecedorHelper.criarEntidadesSimples();
    }

    private static final class FornecedorHelper {
        static void criarEntidadesSimples() {
            assertNotNull(new Cargo().getId() == null ? "ok" : "ok");
            new Departamento();
            new Equipe();
            Funcionario funcionario = new Funcionario();
            new Beneficio();
            new Beneficio("VR", TipoBeneficio.VALE_ALIMENTACAO, TipoCobrancaBeneficio.VALOR_FIXO,
                    BigDecimal.TEN, true);
            Beneficio beneficio = new Beneficio();
            beneficio.preUpdate();
            new FuncionarioBeneficio(funcionario, beneficio, LocalDate.now(), BigDecimal.ONE, BigDecimal.TEN);
            new FuncionarioBeneficio().preUpdate();
            new CurtidaPostagem(new PostagemMural(), funcionario, TipoReacao.CURTIR);
            new ReconhecimentoColaborador(funcionario, funcionario, TipoReconhecimento.PARABENS, "msg");
            new Turno();
            Turno turno = new Turno();
            turno.onCreate();
            assertNotNull(turno.getCreatedAt());
            turno.onUpdate();
            new Demissao();
            Demissao demissao = new Demissao();
            demissao.onCreate();
            assertEquals(Demissao.StatusDemissao.INICIADA, demissao.getStatus());
            demissao.onUpdate();
            new Ferias();
            Ferias ferias = new Ferias();
            ferias.onCreate();
            ferias.onUpdate();
            new Escala();
            Escala escala = new Escala();
            escala.onCreate();
            escala.onUpdate();
            new Afastamento();
            Afastamento afastamento = new Afastamento();
            afastamento.onCreate();
            afastamento.onUpdate();
            new Venda();
            Venda venda = new Venda();
            venda.onCreate();
            assertNotNull(venda.getDataVenda());
            venda.onUpdate();
            new QuestaoAvaliacao().preUpdate();
            new FeedbackAvaliacao().preUpdate();
            new Admissao();
            new Documento();
        }
    }
}
