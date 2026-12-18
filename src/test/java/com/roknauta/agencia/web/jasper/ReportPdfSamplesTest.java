package com.roknauta.agencia.web.jasper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Image;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.roknauta.agencia.dto.documento.ContratoDTO;
import com.roknauta.agencia.dto.documento.BilheteAereoDTO;
import com.roknauta.agencia.dto.AgenciaDTO;
import com.roknauta.agencia.dto.CidadeDTO;
import com.roknauta.agencia.dto.PaisDTO;
import com.roknauta.agencia.dto.AeroportoDTO;
import com.roknauta.agencia.dto.documento.EmissaoDTO;
import com.roknauta.agencia.dto.documento.OrcamentoDTO;
import com.roknauta.agencia.domain.documento.FormaPagamento;
import com.roknauta.agencia.domain.documento.StatusOrcamento;
import com.roknauta.agencia.domain.documento.StatusContrato;
import com.roknauta.agencia.domain.documento.CanalAceiteContrato;
import com.roknauta.agencia.domain.documento.Moeda;
import com.roknauta.agencia.domain.CabineAerea;
import com.roknauta.agencia.dto.documento.DocumentoViagemDTO;
import com.roknauta.agencia.dto.documento.ServicoDTO;
import com.roknauta.agencia.dto.documento.FotoHospedagemDTO;
import com.roknauta.agencia.dto.documento.TaxaDTO;
import com.roknauta.agencia.dto.documento.TipoTaxaDTO;
import com.roknauta.agencia.dto.documento.TrajetoAereoDTO;
import com.roknauta.agencia.dto.documento.TrechoAereoDTO;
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
        orcamento.setStatus(StatusOrcamento.CONVERTIDO_EM_CONTRATO);
        orcamento.setDataEnvio(Instant.parse("2026-10-09T15:00:00Z"));
        orcamento.setDataInteresseCliente(Instant.parse("2026-10-14T15:00:00Z"));
        orcamento.setAdultos(1);
        orcamento.setCriancas(1);
        orcamento.setBebes(0);
        orcamento.setServicos(new BigDecimal("50.00"));
        TrajetoAereoDTO primeiraIda = DadosRelatoriosTeste.trajetoIdaComQuatroVoos();
        primeiraIda.getTrechos().forEach(trecho -> trecho.setLocalizador("ABC123"));
        primeiraIda.getTrechos().get(2).getVoo().setChegada(LocalTime.of(9, 15));
        primeiraIda.setValor(new BigDecimal("2250.00"));
        TrajetoAereoDTO segundaIda = DadosRelatoriosTeste.trajetoIda();
        TrechoAereoDTO trechoSegundaIda = DadosRelatoriosTeste.trecho("AV216", "CDG", "LIS", LocalTime.of(10, 0),
            LocalTime.of(12, 0), LocalDate.of(2027, 2, 12));
        trechoSegundaIda.setCabine(CabineAerea.EXECUTIVA);
        trechoSegundaIda.setLocalizador("SEGUNDAIDA");
        segundaIda.setTrechos(List.of(trechoSegundaIda));
        segundaIda.setBagagens(List.of(segundaIda.getBagagens().getFirst()));
        segundaIda.setValor(new BigDecimal("350.00"));
        orcamento.setTrajetosAereos(List.of(primeiraIda, segundaIda, DadosRelatoriosTeste.trajetoVolta()));
        preencherCamposOpcionais(orcamento);
        var hospedagem = orcamento.getHospedagens().getFirst();
        hospedagem.setCheckIn(LocalDate.of(2027, 2, 12).atTime(15, 0));
        hospedagem.setObservacoes("Quarto para um adulto e uma criança.");
        hospedagem.setFotos(List.of(fotoFicticia("ACOMODAÇÃO"), fotoFicticia("ÁREA DE LAZER")));
        hospedagem.getFotos().forEach(foto -> foto.setHospedagem(hospedagem));
        orcamento.getTransfers().getFirst().setDataHora(LocalDate.of(2027, 2, 12).atTime(13, 30));
        orcamento.getTrajetosRodoviarios().getFirst().setSaida(LocalDate.of(2027, 2, 14).atTime(9, 30));
        orcamento.getTrajetosRodoviarios().getFirst().setChegada(LocalDate.of(2027, 2, 14).atTime(13, 0));
        var aluguel = orcamento.getAlugueis().getFirst();
        aluguel.setRetirada(LocalDate.of(2027, 2, 14).atTime(14, 0));
        aluguel.setDevolucao(LocalDate.of(2027, 2, 15).atTime(10, 0));
        aluguel.setLocalRetirada("Estação de Campanhã, Porto");
        aluguel.setLocalDevolucao("Centro de Lisboa");
        OrcamentoRelatorioDTO relatorioOrcamento = new OrcamentoRelatorioDTO(orcamento);
        relatorioOrcamento.setElaboradoEm("09/10/2026 12:00");
        relatorioOrcamento.setConsultaPrecosEm("09/10/2026 12:00");
        relatorioOrcamento.setAviso("AMOSTRA DE TESTE — DADOS FICTÍCIOS. " + relatorioOrcamento.getAviso());
        byte[] pdfOrcamento = JasperUtils.gerarOrcamentoPdf(relatorioOrcamento, parametros);
        gravar(diretorio.resolve("orcamento-teste.pdf"), pdfOrcamento);

        ContratoDTO contrato = new ContratoDTO();
        DadosRelatoriosTeste.preencherDocumento(contrato);
        copiarServicos(orcamento, contrato);
        contrato.setOrcamento(orcamento);
        contrato.setStatus(StatusContrato.PAGAMENTO_CONFIRMADO);
        contrato.setDataAceite(Instant.parse("2026-10-15T14:00:00Z"));
        contrato.setCanalAceite(CanalAceiteContrato.EMAIL);
        contrato.setReferenciaAceite("ACEITE-TESTE-001");
        contrato.setDataPagamentoConfirmado(Instant.parse("2026-10-15T15:00:00Z"));
        contrato.setDataAssinatura(Instant.parse("2026-10-15T14:00:00Z"));
        contrato.setRegras("Condições demonstrativas: observar os horários locais e as regras de cada serviço.");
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
        agencia.setFormasPagamentoAceitas(List.of(FormaPagamento.values()));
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
        cidadeAgencia.setNome("Belo Horizonte");
        cidadeAgencia.setEstado("Minas Gerais");
        cidadeAgencia.setPais(orcamento.getOrigem().getPais());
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

        EmissaoDTO emissao = new EmissaoDTO();
        DadosRelatoriosTeste.preencherDocumento(emissao);
        copiarServicos(contrato, emissao);
        emissao.setNumero("EMISSAO-TESTE-2027-001");
        emissao.setDataDocumento(LocalDate.of(2026, 10, 16));
        emissao.setContrato(contrato);
        emissao.setObservacoes("AMOSTRA DE TESTE — DADOS FICTÍCIOS. " + emissao.getObservacoes());
        emissao.setBilhetesAereos(emissao.getTrajetosAereos().stream().flatMap(trajeto -> trajeto.getTrechos().stream())
            .flatMap(trecho -> emissao.getViajantes().stream().map(viajante -> {
                BilheteAereoDTO bilhete = new BilheteAereoDTO();
                bilhete.setViajante(viajante);
                bilhete.setTrechoAereo(trecho);
                int indice = emissao.getViajantes().indexOf(viajante);
                bilhete.setNumeroBilhete("TESTE-" + trecho.getVoo().getNumero() + "-" + (indice + 1));
                bilhete.setAssento(indice == 0 ? "12A" : "12B");
                return bilhete;
            })).toList());
        assertEquals(12, emissao.getBilhetesAereos().size());
        byte[] pdfEmissao = JasperUtils.gerarEmissaoPdf(new EmissaoRelatorioDTO(emissao), parametros);
        gravar(diretorio.resolve("emissao-teste.pdf"), pdfEmissao);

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
        assertTrue(textoEmissao.contains("CONTRATO-TESTE-2027-001"), textoEmissao);
        assertTrue(textoEmissao.contains("TESTE-JJ1234-1"), textoEmissao);
        assertTrue(textoEmissao.contains("12A") && textoEmissao.contains("12B"), textoEmissao);
        assertTrue(textoEmissao.contains("HotelCentralLisboa"), textoEmissao);
        assertTrue(textoEmissao.contains("HTL-789"), textoEmissao);
        assertTrue(textoEmissao.contains("Quarto para um adulto e uma criança.".replaceAll("\\s+", "")), textoEmissao);
        assertTrue(textoEmissao.contains("Orientaçõesparaaviagem"), textoEmissao);
        assertFalse(textoEmissao.contains("Regraseorientações"), textoEmissao);
        assertFalse(textoEmissao.contains("ALTERAÇÃO,CANCELAMENTOEOBSERVAÇÕES"), textoEmissao);
        assertFalse(textoEmissao.contains("Alterações:") || textoEmissao.contains("Cancelamento:")
            || textoEmissao.contains("Reembolso:"), textoEmissao);
        assertFalse(textoEmissao.contains("R$225,00") || textoEmissao.contains("R$1.800,00")
            || textoEmissao.contains("R$300,00"), textoEmissao);
        assertTrue(textoOrcamentoNormalizado.contains("ALTERAÇÃO,CANCELAMENTOEOBSERVAÇÕES"), textoOrcamento);
        assertTrue(textoOrcamentoNormalizado.contains("Reembolso:"), textoOrcamento);
        assertTrue(textoContratoNormalizado.contains("Cancelamento:"), textoContratoNormalizado);
        assertFalse(textoEmissao.contains("VALORESDOSERVIÇO"), textoEmissao);
        assertFalse(textoEmissao.contains("ValorTotal:R$") || textoEmissao.contains("Desconto:R$"), textoEmissao);
        String hospedagemOrcamento = textoOrcamentoNormalizado.split("HOSPEDAGEM", 2)[1];
        assertTrue(
            hospedagemOrcamento.contains("VALORESDOSERVIÇO") && hospedagemOrcamento.contains("ValorTotal:R$1.800"),
            hospedagemOrcamento);
        assertTrue(textoEmissao.contains("AMOSTRADETESTE—DADOSFICTÍCIOS"), textoEmissao);
        assertTrue(textoOrcamentoNormalizado.contains("AMOSTRADETESTE—DADOSFICTÍCIOS"), textoOrcamento);
        assertEquals(new BigDecimal("7808.50"), relatorioOrcamento.getTotal());
        assertTrue(textoEmissao.contains("Viajantes:2"), textoEmissao);
        assertTrue(textoEmissao.contains("TRAJETOAÉREO—IDA"), textoEmissao);
        assertTrue(textoEmissao.contains("TRAJETOAÉREO—VOLTA"), textoEmissao);
        assertTrue(textoEmissao.contains("JJ1234"), textoEmissao);
        assertTrue(textoEmissao.contains("JJ5678"), textoEmissao);
        String[] blocosIda = textoEmissao.split("TRAJETOAÉREO—IDA", -1);
        assertEquals(3, blocosIda.length, textoEmissao);
        assertTrue(blocosIda[1].contains("COMPANHIALOCALIZADORCABINE"), blocosIda[1]);
        assertTrue(blocosIda[1].contains("ABC123ECONOMICA"), blocosIda[1]);
        assertEquals(1, blocosIda[1].split("ABC123ECONOMICA", -1).length - 1, blocosIda[1]);
        assertTrue(blocosIda[1].contains("JJ1234") && blocosIda[1].contains("JJ5678"), blocosIda[1]);
        assertFalse(blocosIda[1].contains("AV216"), blocosIda[1]);
        assertTrue(blocosIda[1].contains("BAGAGENSDOTRAJETO—IDA"), blocosIda[1]);
        String segundaIdaPdf = blocosIda[2].split("TRAJETOAÉREO—VOLTA")[0];
        assertTrue(segundaIdaPdf.contains("COMPANHIALOCALIZADORCABINE"), segundaIdaPdf);
        assertTrue(segundaIdaPdf.contains("SEGUNDAIDAEXECUTIVA"), segundaIdaPdf);
        assertTrue(segundaIdaPdf.contains("AV216") && segundaIdaPdf.contains("BAGAGENSDOTRAJETO—IDA"), segundaIdaPdf);
        assertFalse(segundaIdaPdf.contains("JJ1234") || segundaIdaPdf.contains("JJ5678"), segundaIdaPdf);
        assertFalse(segundaIdaPdf.contains("MaladeMão") || segundaIdaPdf.contains("ItemPessoal"), segundaIdaPdf);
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

    private static void copiarServicos(DocumentoViagemDTO origem, DocumentoViagemDTO destino) {
        destino.setCliente(origem.getCliente());
        destino.setViajantes(origem.getViajantes());
        destino.setTrajetosAereos(origem.getTrajetosAereos());
        destino.setTrajetosRodoviarios(origem.getTrajetosRodoviarios());
        destino.setHospedagens(origem.getHospedagens());
        destino.setTransfers(origem.getTransfers());
        destino.setAlugueis(origem.getAlugueis());
        destino.setSegurosViagem(origem.getSegurosViagem());
        destino.setESims(origem.getESims());
        destino.setMoeda(origem.getMoeda());
    }

    private static void preencherCamposOpcionais(DocumentoViagemDTO documento) {
        documento.setMoeda(Moeda.BRL);
        documento.getOrigem().setFusoHorario("America/Sao_Paulo");
        documento.getHospedagens()
            .forEach(hospedagem -> hospedagem.getHotelSelecionado().getCidade().setFusoHorario("Europe/Lisbon"));
        documento.getTrajetosRodoviarios().forEach(trajeto -> {
            trajeto.getOrigem().setFusoHorario("Europe/Lisbon");
            trajeto.getDestino().setFusoHorario("Europe/Lisbon");
        });
        documento.getTrajetosAereos().forEach(trajeto -> trajeto.getTrechos().forEach(trecho -> {
            trecho.getVoo().getCompanhiaAerea().setPais(documento.getOrigem().getPais());
            preencherCidadeAeroporto(trecho.getVoo().getOrigem());
            preencherCidadeAeroporto(trecho.getVoo().getDestino());
        }));
        Stream.<List<? extends ServicoDTO>>of(documento.getTrajetosAereos(), documento.getTrajetosRodoviarios(),
            documento.getHospedagens(), documento.getTransfers(), documento.getAlugueis(), documento.getSegurosViagem(),
            documento.getESims()).flatMap(List::stream).forEach(servico -> {
                servico.setMoeda(Moeda.BRL);
                if (servico.getTaxas().isEmpty()) {
                    TipoTaxaDTO tipo = new TipoTaxaDTO();
                    tipo.setNome("Taxa demonstrativa");
                    tipo.setDescricao("Taxa fictícia para validar a apresentação de valores.");
                    tipo.setAtivo(true);
                    TaxaDTO taxa = new TaxaDTO();
                    taxa.setTipoTaxa(tipo);
                    taxa.setValor(new BigDecimal("12.50"));
                    taxa.setMoeda(Moeda.BRL);
                    servico.setTaxas(List.of(taxa));
                    servico.setDesconto(new BigDecimal("12.50"));
                }
                servico.getTaxas().forEach(taxa -> {
                    if (taxa.getTipoTaxa().getDescricao() == null) {
                        taxa.getTipoTaxa().setDescricao("Taxa fictícia para teste.");
                    }
                });
                servico.setReembolso("Reembolso demonstrativo conforme condições de cancelamento.");
                if (servico.getRegrasAlteracao() == null) {
                    servico.setRegrasAlteracao("Alteração demonstrativa sujeita à disponibilidade.");
                }
                if (servico.getRegrasCancelamento() == null) {
                    servico.setRegrasCancelamento("Cancelamento demonstrativo conforme condições do prestador.");
                }
                if (servico.getObservacoes() == null) {
                    servico.setObservacoes("Observações fictícias para revisão do documento.");
                }
            });
    }

    private static void preencherCidadeAeroporto(AeroportoDTO aeroporto) {
        CidadeDTO cidade = aeroporto.getCidadeAtendida();
        PaisDTO pais = cidade.getPais();
        switch (aeroporto.getCodigoIata()) {
            case "CNF" -> {
                cidade.setNome("Belo Horizonte");
                cidade.setEstado("Minas Gerais");
                cidade.setFusoHorario("America/Sao_Paulo");
            }
            case "GRU" -> {
                cidade.setNome("Guarulhos");
                cidade.setEstado("São Paulo");
                cidade.setFusoHorario("America/Sao_Paulo");
            }
            case "LIS" -> {
                cidade.setNome("Lisboa");
                cidade.setEstado("Lisboa");
                cidade.setFusoHorario("Europe/Lisbon");
                pais.setNome("Portugal");
                pais.setSigla("PT");
            }
            case "MAD" -> {
                cidade.setNome("Madrid");
                cidade.setEstado("Madrid");
                cidade.setFusoHorario("Europe/Madrid");
                pais.setNome("Espanha");
                pais.setSigla("ES");
            }
            case "CDG" -> {
                cidade.setNome("Paris");
                cidade.setEstado("Île-de-France");
                cidade.setFusoHorario("Europe/Paris");
                pais.setNome("França");
                pais.setSigla("FR");
            }
            default ->
                throw new IllegalArgumentException("Aeroporto não previsto na amostra: " + aeroporto.getCodigoIata());
        }
    }

    private static FotoHospedagemDTO fotoFicticia(String legenda) throws Exception {
        BufferedImage imagem = new BufferedImage(640, 360, BufferedImage.TYPE_INT_RGB);
        Graphics2D grafico = imagem.createGraphics();
        grafico.setColor(new Color(0xEAF0F6));
        grafico.fillRect(0, 0, 640, 360);
        grafico.setColor(new Color(0x003366));
        grafico.setFont(new Font("SansSerif", Font.BOLD, 28));
        grafico.drawString(legenda, 30, 155);
        grafico.setFont(new Font("SansSerif", Font.PLAIN, 20));
        grafico.drawString("IMAGEM FICTÍCIA PARA TESTE", 30, 205);
        grafico.dispose();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(imagem, "png", bytes);
        FotoHospedagemDTO foto = new FotoHospedagemDTO();
        foto.setConteudo(bytes.toByteArray());
        return foto;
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
