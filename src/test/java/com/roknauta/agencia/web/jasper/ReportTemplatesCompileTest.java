package com.roknauta.agencia.web.jasper;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import com.roknauta.agencia.web.jasper.documento.comum.BlocoTextoRelatorioDTO;

class ReportTemplatesCompileTest {

    @Test
    void deveCompilarTemplatesDeRelatorios() throws Exception {
        List<String> templates =
            List.of("orcamento.jrxml", "emissao.jrxml", "emissao-trajeto-aereo.jrxml", "emissao-hospedagens.jrxml",
                "contrato.jrxml", "contrato-blocos.jrxml", "servicos/servico-hospedagens.jrxml",
                "servicos/servico-transfer.jrxml", "servicos/servico-trajeto-rodoviario.jrxml",
                "servicos/servico-trajeto-aereo.jrxml", "servicos/servico-seguro-viagem.jrxml",
                "servicos/servico-e-sim.jrxml", "servicos/servico-aluguel-veiculo.jrxml");

        for (String template : templates) {
            JasperReport report = JasperUtils.compilar(template);
            assertNotNull(report, template);
        }
    }

    @Test
    void deveSepararBlocosDoContratoMesmoQuandoOTextoEstica() throws Exception {
        var blocos = List.of(new BlocoTextoRelatorioDTO("Primeiro bloco", "Linha de conteúdo\n".repeat(8), false),
            new BlocoTextoRelatorioDTO("Segundo bloco", "Conteúdo curto", false),
            new BlocoTextoRelatorioDTO("Terceiro bloco", "Outro conteúdo", false));
        var impressao = JasperFillManager.fillReport(JasperUtils.compilar("contrato-blocos.jrxml"), new HashMap<>(),
            new JRBeanCollectionDataSource(blocos));
        assertEquals(1, impressao.getPages().size());
        List<JRPrintText> textos = impressao.getPages().getFirst().getElements().stream()
            .filter(JRPrintText.class::isInstance).map(JRPrintText.class::cast).toList();
        assertEquals(6, textos.size());
        for (int indice = 1; indice < textos.size() - 1; indice += 2) {
            JRPrintText conteudo = textos.get(indice);
            JRPrintText proximoTitulo = textos.get(indice + 1);
            assertTrue(proximoTitulo.getY() - (conteudo.getY() + conteudo.getHeight()) >= 10,
                "Deve haver pelo menos 10 pontos entre os blocos.");
        }
    }
}
