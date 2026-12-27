package br.com.callcenter.modulorelatorios.application;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RelatorioPdfServiceTest {

    private final RelatorioPdfService service = new RelatorioPdfService();

    @Test
    void geraPdfComLinhasESecao() throws Exception {
        byte[] pdf = service.gerarRelatorio("Titulo", "Sub", List.of(
                new String[]{"Secao", "", "SECAO"},
                new String[]{"Label", "Valor"},
                new String[]{"SemValor", null}
        ));
        assertNotNull(pdf);
        assertTrue(pdf.length > 100);
        assertEquals('%', (char) pdf[0]);
    }

    @Test
    void geraPdfSemSubtitulo() throws Exception {
        byte[] pdf = service.gerarRelatorio("Titulo", "  ", java.util.List.<String[]>of(new String[]{"A", "B"}));
        assertTrue(pdf.length > 100);
    }

    @Test
    void geraPdfComMuitasLinhas_cortaOverflow() throws Exception {
        List<String[]> linhas = new java.util.ArrayList<>();
        for (int i = 0; i < 80; i++) linhas.add(new String[]{"L" + i, "V" + i});
        byte[] pdf = service.gerarRelatorio("T", null, linhas);
        assertTrue(pdf.length > 100);
    }
}
