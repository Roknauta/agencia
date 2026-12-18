package com.roknauta.agencia.web.jasper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Image;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.roknauta.agencia.dto.documento.ContratoDTO;
import com.roknauta.agencia.dto.documento.BilheteAereoDTO;
import com.roknauta.agencia.dto.AgenciaDTO;
import com.roknauta.agencia.dto.CidadeDTO;
import com.roknauta.agencia.dto.documento.EmissaoDTO;
import com.roknauta.agencia.dto.documento.OrcamentoDTO;
import com.roknauta.agencia.domain.documento.FormaPagamento;
import com.roknauta.agencia.web.jasper.documento.comum.BlocoTextoRelatorioDTO;
import com.roknauta.agencia.web.jasper.documento.contrato.ContratoRelatorioDTO;
import com.roknauta.agencia.web.jasper.documento.emissao.EmissaoRelatorioDTO;
import com.roknauta.agencia.web.jasper.documento.orcamento.OrcamentoRelatorioDTO;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;

class ReportPdfSamplesTest {

    @Test
    void deveGerarCopiasPdfDeTesteDosTresRelatorios() throws Exception {
        Path diretorio = Path.of("target", "test-relatorios");
        Files.createDirectories(diretorio);

        Image logo;
        try (InputStream recurso = JasperUtils.abrirRecurso("logo-jbd.png")) {
            logo = ImageIO.read(recurso);
        }
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("LOGO", logo);

        OrcamentoDTO orcamento = DadosRelatoriosTeste.orcamentoCompleto();
        orcamento.setTrajetosAereos(
            List.of(DadosRelatoriosTeste.trajetoIdaComQuatroVoos(), DadosRelatoriosTeste.trajetoVolta()));
        byte[] pdfOrcamento = JasperUtils.gerarOrcamentoPdf(new OrcamentoRelatorioDTO(orcamento), parametros);
        gravar(diretorio.resolve("orcamento-teste.pdf"), pdfOrcamento);

        EmissaoDTO emissao = new EmissaoDTO();
        DadosRelatoriosTeste.preencherDocumento(emissao);
        emissao.setDataDocumento(LocalDate.of(2026, 10, 9));
        ContratoDTO contratoEmissao = new ContratoDTO();
        contratoEmissao.setNumero("CTR-2026-001");
        emissao.setContrato(contratoEmissao);
        emissao.setBilhetesAereos(orcamento.getTrajetosAereos().getFirst().getTrechos().stream()
            .flatMap(trecho -> emissao.getViajantes().stream().map(viajante -> {
                BilheteAereoDTO bilhete = new BilheteAereoDTO();
                bilhete.setViajante(viajante);
                bilhete.setTrechoAereo(trecho);
                return bilhete;
            })).toList());
        assertEquals(8, emissao.getBilhetesAereos().size());
        byte[] pdfEmissao = JasperUtils.gerarPdf("emissao.jrxml", new EmissaoRelatorioDTO(emissao), parametros);
        gravar(diretorio.resolve("emissao-teste.pdf"), pdfEmissao);

        ContratoDTO contrato = new ContratoDTO();
        DadosRelatoriosTeste.preencherDocumento(contrato);
        contrato.setOrcamento(orcamento);
        contrato.setCondicoesPagamento(
            "AMOSTRA FICTÍCIA: cartão de crédito, 6 parcelas sem juros: 5 parcelas de R$ 1.301,42 e a última de R$ 1.301,40. Total parcelado: R$ 7.808,50. A forma e as condições devem ser confirmadas e aprovadas antes de qualquer pagamento.");
        contrato.setDataDocumento(LocalDate.of(2026, 10, 15));
        contrato.setDataConsultaPrecos(java.time.Instant.parse("2026-10-15T13:00:00Z"));
        contrato.setNumero("CONTRATO-TESTE-2027-001");
        contrato.setReferenciaPreReserva("PR-PT-2027-0210-TESTE");
        contrato.setPreReservaValidaAte(java.time.Instant.parse("2026-10-16T16:00:00Z"));
        AgenciaDTO agencia = new AgenciaDTO();
        agencia.setRazaoSocial("JBD Viagens Ltda. (dados demonstrativos)");
        agencia.setNomeFantasia("JBD Viagens");
        agencia.setCnpj("00.000.000/0001-00 (fictício)");
        agencia.setEndereco("Av. Afonso Pena, 1500, sala 804, Belo Horizonte/MG (fictício)");
        agencia.setEmail("atendimento@agencia-teste.example");
        agencia.setTelefone("(31) 3333-4444 (fictício)");
        agencia.setRepresentante("Mariana Oliveira (fictícia)");
        agencia.setCadastur("00.000000.00.0000 (fictício)");
        agencia.setHorario("Segunda a sexta, 9h às 18h (demonstrativo)");
        agencia.setUrgencia("Plantão 24h (31) 99999-8888 (fictício)");
        agencia.setFormasPagamentoAceitas(
            List.of(FormaPagamento.PIX, FormaPagamento.CARTAO_CREDITO, FormaPagamento.TRANSFERENCIA));
        agencia.setBanco("Banco de Exemplo (fictício)");
        agencia.setCodigoBanco("000");
        agencia.setAgenciaBancaria("0001");
        agencia.setContaBancaria("12345-6");
        agencia.setTipoConta("Conta corrente (fictícia)");
        agencia.setTitularConta("JBD Viagens Ltda. (fictício)");
        agencia.setDocumentoTitularConta("00.000.000/0001-00 (fictício)");
        agencia.setChavePix("00.000.000/0001-00 (fictícia)");
        agencia.setAvisoPagamento(
            "A agência nunca solicita pagamento para CPF ou CNPJ diferente dos dados oficiais acima (texto demonstrativo).");
        CidadeDTO cidadeAgencia = new CidadeDTO();
        cidadeAgencia.setFusoHorario("America/Sao_Paulo");
        agencia.setCidade(cidadeAgencia);
        ContratoRelatorioDTO relatorioContrato = new ContratoRelatorioDTO(contrato, agencia);
        String textoContratoSemAviso = textoPdf(JasperUtils.gerarContratoPdf(relatorioContrato, Map.of()))
            .replace("\u00a0", "").replaceAll("\\s+", "");
        assertFalse(textoContratoSemAviso.contains("AMOSTRADETESTE"), textoContratoSemAviso);
        assertFalse(textoContratoSemAviso.contains("Documentodemonstrativopararevisão"), textoContratoSemAviso);
        assertTrue(textoContratoSemAviso.contains("DadosdocontratanteNome:JoanaExemploCPF:000.000.000-00"),
            textoContratoSemAviso);
        assertTrue(textoContratoSemAviso.contains("E-mail:joana.exemplo@example.test"), textoContratoSemAviso);
        assertTrue(
            textoContratoSemAviso.contains("Voo:JJ1234AeroportodeOrigem:AeroportoCNF(CNF)"
                + "AeroportodeDestino:AeroportoGRU(GRU)Partida:10/02/202708:00Chegada:10/02/202709:15"),
            textoContratoSemAviso);

        relatorioContrato.getConteudoContrato().addFirst(new BlocoTextoRelatorioDTO(
            "AMOSTRA DE TESTE — DADOS E CONDIÇÕES FICTÍCIOS",
            "Documento demonstrativo para revisão. Não é oferta, reserva, contrato para assinatura nem instrução de pagamento. Dados, empresas, fornecedores, documentos, localizadores, regras e valores foram inventados para teste.",
            false));
        byte[] pdfContrato = JasperUtils.gerarContratoPdf(relatorioContrato, Map.of());
        gravar(diretorio.resolve("contrato-teste.pdf"), pdfContrato);
        gravar(Path.of("target", "contrato-teste-completo-2027.pdf"), pdfContrato);

        assertTrue(pdfOrcamento.length > 1000);
        assertTrue(pdfEmissao.length > 1000);
        assertTrue(pdfContrato.length > 1000);
        String textoOrcamento = textoPdf(pdfOrcamento);
        String textoOrcamentoNormalizado = textoOrcamento.replaceAll("\\s+", "");
        String textoContratoNormalizado = textoPdf(pdfContrato).replace("\u00a0", "").replaceAll("\\s+", "");
        String textoEmissao = textoPdf(pdfEmissao).replaceAll("\\s+", "");
        assertTrue(textoOrcamentoNormalizado.contains("JJ1234"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("JJ5678"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("JJ9012"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("JJ3456"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("TP1020"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("VOOS"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("TRAJETOAÉREO—IDA"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("TRAJETOAÉREO—VOLTA"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("DETALHESADICIONAIS"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("CABINE"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("TARIFA"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("BAGAGENS"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("Desconto:R$5"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("TaxaEmbarque:R$8,5"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("ValorTotal:R$78,5"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("1BagagemDespachada"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("1MaladeMão"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("1ItemPessoal"), textoOrcamento);
        assertTrue(textoContratoNormalizado.contains("Passagensaéreas"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("PR-PT-2027-0210-TESTE"), textoContratoNormalizado);
        assertTrue(textoEmissao.contains("CTR-2026-001"), textoEmissao);
        assertTrue(textoEmissao.contains("Viajantes:2"), textoEmissao);
        assertTrue(textoEmissao.contains("TRAJETOAÉREO—IDA"), textoEmissao);
        assertTrue(textoEmissao.contains("TRAJETOAÉREO—VOLTA"), textoEmissao);
        assertTrue(textoEmissao.contains("JJ1234"), textoEmissao);
        assertTrue(textoEmissao.contains("JJ5678"), textoEmissao);
        assertTrue(textoContratoNormalizado.contains("ViaçãoExemplo"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("HotelCentralLisboa"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("TransferExemplo"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("Alugueldeveículo"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("SeguradoraExemplo"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("eSIM"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("Valor total dos serviços".replaceAll("\\s+", "")),
            textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("R$7.808,50"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("BancodeExemplo(fictício)"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("Transferênciabancária"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("setemiloitocentoseoitoreaisecinquentacentavos"),
            textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("6parcelassemjuros"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("Nosserviçosrodoviários"), textoContratoNormalizado);
        assertTrue(textoContratoNormalizado.contains("Documentodemonstrativopararevisão"), textoContratoNormalizado);
    }

    private static void gravar(Path caminho, byte[] conteudo) throws Exception {
        Files.write(caminho, conteudo);
    }

    private static String textoPdf(byte[] conteudo) throws Exception {
        PdfReader reader = new PdfReader(conteudo);
        StringBuilder texto = new StringBuilder();
        PdfTextExtractor extrator = new PdfTextExtractor(reader);
        for (int pagina = 1; pagina <= reader.getNumberOfPages(); pagina++) {
            texto.append(extrator.getTextFromPage(pagina));
        }
        reader.close();
        return texto.toString();
    }
}
