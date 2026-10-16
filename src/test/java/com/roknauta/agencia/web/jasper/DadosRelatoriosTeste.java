package com.roknauta.agencia.web.jasper;

import java.math.BigDecimal;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Base64;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import com.roknauta.agencia.domain.CabineAerea;
import com.roknauta.agencia.domain.SentidoVoo;
import com.roknauta.agencia.domain.TipoBagagem;
import com.roknauta.agencia.domain.documento.CategoriaTrajetoRodoviario;
import com.roknauta.agencia.domain.documento.CategoriaVeiculo;
import com.roknauta.agencia.domain.documento.LocadoraVeiculo;
import com.roknauta.agencia.domain.documento.RegimeHospedagem;
import com.roknauta.agencia.domain.documento.TipoDocumentoViajante;
import com.roknauta.agencia.domain.documento.TipoTransfer;
import com.roknauta.agencia.dto.AeroportoDTO;
import com.roknauta.agencia.dto.CompanhiaAereaDTO;
import com.roknauta.agencia.dto.HotelDTO;
import com.roknauta.agencia.dto.CidadeDTO;
import com.roknauta.agencia.dto.ClienteDTO;
import com.roknauta.agencia.dto.PaisDTO;
import com.roknauta.agencia.dto.documento.AluguelVeiculoDTO;
import com.roknauta.agencia.dto.documento.BagagemTrajetoAereoDTO;
import com.roknauta.agencia.dto.documento.ESimDTO;
import com.roknauta.agencia.dto.documento.FotoHospedagemDTO;
import com.roknauta.agencia.dto.documento.HospedagemDTO;
import com.roknauta.agencia.dto.documento.OrcamentoDTO;
import com.roknauta.agencia.dto.documento.SeguroViagemDTO;
import com.roknauta.agencia.dto.documento.TrajetoAereoDTO;
import com.roknauta.agencia.dto.documento.TrajetoRodoviarioDTO;
import com.roknauta.agencia.dto.documento.TaxaDTO;
import com.roknauta.agencia.dto.documento.TipoTaxaDTO;
import com.roknauta.agencia.dto.documento.TrechoAereoDTO;
import com.roknauta.agencia.dto.documento.TransferDTO;
import com.roknauta.agencia.dto.documento.ViajanteDTO;
import com.roknauta.agencia.dto.documento.VooDTO;

public final class DadosRelatoriosTeste {

    private static final LocalDate DATA_PARTIDA = LocalDate.of(2027, 2, 10);

    private DadosRelatoriosTeste() {}

    public static OrcamentoDTO orcamentoCompleto() {
        OrcamentoDTO orcamento = new OrcamentoDTO();
        preencherDocumento(orcamento);
        orcamento.setValidadeAte(LocalDate.of(2026, 10, 20));
        orcamento.setAdultos(2);
        orcamento.setCriancas(1);
        orcamento.setBebes(1);
        orcamento.setPagamento(
            "AMOSTRA FICTÍCIA: cartão de crédito, 6 parcelas sem juros: 5 parcelas de R$ 1.301,42 e a última de R$ 1.301,40. Total parcelado: R$ 7.808,50. A forma e as condições devem ser confirmadas e aprovadas antes de qualquer pagamento.");
        orcamento.setServicos(new BigDecimal("100.00"));
        orcamento.setDesconto(new BigDecimal("50.00"));
        return orcamento;
    }

    public static void preencherDocumento(com.roknauta.agencia.dto.documento.DocumentoViagemDTO documento) {
        documento.setNumero("DOC-TESTE-2027-001");
        ClienteDTO cliente = new ClienteDTO();
        cliente.setNome("Joana Exemplo");
        cliente.setCpf("000.000.000-00");
        cliente.setEmail("joana.exemplo@example.test");
        cliente.setTelefone("(31) 90000-0000 (fictício)");
        cliente.setEndereco("Rua Exemplo, 100, Belo Horizonte/MG (fictício)");
        documento.setCliente(cliente);
        documento.setConsultor("Ana Consultora");
        documento.setDataDocumento(LocalDate.of(2026, 10, 9));
        documento.setOrigem(cidade("Belo Horizonte", "MG"));
        documento.setDestino("Lisboa, Portugal");
        documento.setInicio(DATA_PARTIDA);
        documento.setFim(DATA_PARTIDA.plusDays(8));
        documento.setObservacoes("Apresentar-se com antecedência e conferir os documentos.");

        ViajanteDTO adulto = viajante("Joana Exemplo", "12345678900", LocalDate.of(1988, 3, 14));
        ViajanteDTO crianca = viajante("Lucas Exemplo", "98765432100", LocalDate.of(2017, 8, 2));
        documento.setViajantes(List.of(adulto, crianca));
        documento.setTrajetosAereos(List.of(trajetoIda(), trajetoVolta()));
        documento.setTrajetosRodoviarios(List.of(trajetoRodoviario()));
        documento.setHospedagens(List.of(hospedagem()));
        documento.setTransfers(List.of(transfer("Aeroporto → hotel", new BigDecimal("180.00")),
            transfer("Hotel → aeroporto", new BigDecimal("170.00"))));
        documento.setAlugueis(List.of(aluguel("LOC-101", new BigDecimal("900.00"))));
        documento.setSegurosViagem(List.of(seguro(adulto, crianca)));
        documento.setESims(List.of(esim()));
    }

    public static TrajetoAereoDTO trajetoIda() {
        TrechoAereoDTO primeiroTrecho =
            trecho("JJ1234", "CNF", "GRU", LocalTime.of(8, 0), LocalTime.of(9, 15), DATA_PARTIDA);
        primeiroTrecho.setLocalizador("ABC123");
        TrechoAereoDTO segundoTrecho =
            trecho("JJ5678", "GRU", "LIS", LocalTime.of(12, 0), LocalTime.of(23, 5), DATA_PARTIDA);
        segundoTrecho.setLocalizador("ABC456");
        TrajetoAereoDTO trajeto = new TrajetoAereoDTO();
        trajeto.setSentido(SentidoVoo.IDA);
        trajeto.setTrechos(List.of(primeiroTrecho, segundoTrecho));
        trajeto.setBagagens(List.of(bagagem(TipoBagagem.BAGAGEM_DESPACHADA, 1), bagagem(TipoBagagem.BAGAGEM_DE_MAO, 1),
            bagagem(TipoBagagem.ITEM_PESSOAL, 1)));
        trajeto.setValor(new BigDecimal("2600.00"));
        trajeto.setRegrasCancelamento(
            "Exemplo: cancelamento até 24 horas após a compra sem ônus, se elegível; depois, multa de R$ 450,00 por passageiro mais diferença tarifária, conforme regra fictícia da tarifa. Confirmar regra real do bilhete antes da venda.");
        trajeto.setRegrasAlteracao(
            "Exemplo: alteração mediante taxa fictícia de R$ 300,00 por passageiro mais diferença tarifária; confirmar a regra real da companhia e da tarifa.");
        return trajeto;
    }

    public static TrajetoAereoDTO trajetoIdaComQuatroVoos() {
        TrajetoAereoDTO trajeto = trajetoIda();
        List<TrechoAereoDTO> trechos = new java.util.ArrayList<>(trajeto.getTrechos());
        trechos.add(trecho("JJ9012", "LIS", "MAD", LocalTime.of(7, 0), LocalTime.of(8, 15), DATA_PARTIDA.plusDays(1)));
        trechos.add(trecho("JJ3456", "MAD", "CDG", LocalTime.of(11, 0), LocalTime.of(13, 0), DATA_PARTIDA.plusDays(1)));
        trajeto.setTrechos(trechos);
        return trajeto;
    }

    public static TrajetoAereoDTO trajetoVolta() {
        TrechoAereoDTO trecho =
            trecho("TP1020", "LIS", "CNF", LocalTime.of(10, 0), LocalTime.of(18, 20), DATA_PARTIDA.plusDays(8));
        trecho.setLocalizador("XYZ789");
        TrajetoAereoDTO trajeto = new TrajetoAereoDTO();
        trajeto.setSentido(SentidoVoo.VOLTA);
        trajeto.setTrechos(List.of(trecho));
        trajeto.setBagagens(List.of(bagagem(TipoBagagem.BAGAGEM_DESPACHADA, 1)));
        trajeto.setValor(new BigDecimal("1900.00"));
        return trajeto;
    }

    public static TrechoAereoDTO trecho(String numero, String origem, String destino, LocalTime partida,
        LocalTime chegada, LocalDate data) {
        CompanhiaAereaDTO companhia = new CompanhiaAereaDTO();
        companhia.setNome("Companhia Exemplo");
        VooDTO voo = new VooDTO();
        voo.setNumero(numero);
        voo.setDataReferencia(data);
        voo.setCompanhiaAerea(companhia);
        voo.setOrigem(aeroporto(origem));
        voo.setDestino(aeroporto(destino));
        voo.setPartida(partida);
        voo.setChegada(chegada);
        TrechoAereoDTO trecho = new TrechoAereoDTO();
        trecho.setVoo(voo);
        trecho.setDataPartida(data);
        trecho.setDataChegada(chegada.isBefore(partida) ? data.plusDays(1) : data);
        trecho.setCabine(CabineAerea.ECONOMICA);
        trecho.setTarifaAerea("Light Flex");
        return trecho;
    }

    private static AeroportoDTO aeroporto(String iata) {
        AeroportoDTO aeroporto = new AeroportoDTO();
        aeroporto.setCodigoIata(iata);
        aeroporto.setNome("Aeroporto " + iata);
        aeroporto.setCidadeAtendida(cidade(iata, "Brasil"));
        return aeroporto;
    }

    private static BagagemTrajetoAereoDTO bagagem(TipoBagagem tipoBagagem, int quantidade) {
        BagagemTrajetoAereoDTO bagagem = new BagagemTrajetoAereoDTO();
        bagagem.setTipoBagagem(tipoBagagem);
        bagagem.setQuantidade(quantidade);
        return bagagem;
    }

    private static TrajetoRodoviarioDTO trajetoRodoviario() {
        TrajetoRodoviarioDTO trajeto = new TrajetoRodoviarioDTO();
        trajeto.setTransportadora("Viação Exemplo");
        trajeto.setOrigem(paisCidade("Lisboa", "Lisboa", "Portugal", "PT"));
        trajeto.setDestino(paisCidade("Porto", "Porto", "Portugal", "PT"));
        trajeto.setTerminalEmbarque("Terminal Oriente");
        trajeto.setTerminalDesembarque("Terminal Campanhã");
        trajeto.setCategoria(CategoriaTrajetoRodoviario.EXECUTIVO);
        trajeto.setLocalizador("BUS-456 (fictício)");
        trajeto.setRegrasAlteracao(
            "Exemplo de teste: alteração até 24 horas antes, sujeita à disponibilidade e taxa de EUR 5,00 pela transportadora.");
        trajeto.setRegrasCancelamento(
            "Exemplo de teste para trecho em Portugal: cancelamento até 48 horas antes com retenção de 10%; depois, retenção de 50%; no-show sem reembolso, conforme regra fictícia da transportadora. Aplicam-se as regras reais e a legislação do local do serviço.");
        trajeto.setBagagem("1 mala de até 23 kg");
        trajeto.setSaida(DATA_PARTIDA.plusDays(2).atTime(9, 30));
        trajeto.setChegada(DATA_PARTIDA.plusDays(2).atTime(13, 0));
        trajeto.setValor(new BigDecimal("75.00"));
        trajeto.setDesconto(new BigDecimal("5.00"));
        TipoTaxaDTO taxaEmbarque = new TipoTaxaDTO();
        taxaEmbarque.setNome("Embarque");
        TaxaDTO taxa = new TaxaDTO();
        taxa.setTipoTaxa(taxaEmbarque);
        taxa.setValor(new BigDecimal("8.50"));
        trajeto.setTaxas(List.of(taxa));
        return trajeto;
    }

    private static HospedagemDTO hospedagem() {
        HotelDTO hotel = new HotelDTO();
        hotel.setNome("Hotel Central Lisboa");
        hotel.setCidade(paisCidade("Lisboa", "Lisboa", "Portugal", "PT"));
        hotel.setEndereco("Rua de Exemplo, 100");
        HospedagemDTO hospedagem = new HospedagemDTO();
        hospedagem.setHotelSelecionado(hotel);
        hospedagem.setCheckIn(DATA_PARTIDA.atTime(15, 0));
        hospedagem.setCheckOut(DATA_PARTIDA.plusDays(8).atTime(11, 0));
        hospedagem.setLocalizador("HTL-789");
        hospedagem.setAcomodacao("Quarto familiar");
        hospedagem.setQuartos(1);
        hospedagem.setRegime(RegimeHospedagem.CAFE_DA_MANHA);
        hospedagem.setRegrasCancelamento(
            "Exemplo: cancelamento grátis até 48 horas antes do check-in; depois, cobrança de 1 diária (R$ 225,00); no-show: 100% da hospedagem (R$ 1.800,00). Confirmar política real do hotel.");
        hospedagem.setRegrasAlteracao(
            "Exemplo: alteração até 48 horas antes, sujeita à disponibilidade e diferença de tarifa.");
        hospedagem.setIncluidos("Café da manhã e Wi-Fi");
        hospedagem.setNaoIncluidos("Estacionamento");
        hospedagem.setValor(new BigDecimal("1800.00"));
        hospedagem.setObservacoes("Quarto para dois adultos e duas crianças.");
        hospedagem.setFotos(fotosHospedagem());
        return hospedagem;
    }

    private static List<FotoHospedagemDTO> fotosHospedagem() {
        Path diretorio = Path.of(System.getProperty("agencia.test.hospedagem.fotos", "/home/douglas/tmp/img"));
        if (!Files.isDirectory(diretorio)) {
            return List.of(fotoFallback());
        }
        try (Stream<Path> arquivos = Files.list(diretorio)) {
            List<FotoHospedagemDTO> fotos = arquivos.filter(Files::isRegularFile).filter(DadosRelatoriosTeste::ehImagem)
                .sorted(Comparator.comparing(Path::getFileName)).map(DadosRelatoriosTeste::carregarFoto).toList();
            return fotos.isEmpty() ? List.of(fotoFallback()) : fotos;
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível carregar as fotos de hospedagem para o relatório de teste",
                e);
        }
    }

    private static boolean ehImagem(Path arquivo) {
        String nome = arquivo.getFileName().toString().toLowerCase(java.util.Locale.ROOT);
        return nome.endsWith(".png") || nome.endsWith(".jpg") || nome.endsWith(".jpeg");
    }

    private static FotoHospedagemDTO carregarFoto(Path arquivo) {
        try {
            BufferedImage original = ImageIO.read(arquivo.toFile());
            if (original == null) {
                throw new IOException("Formato de imagem não reconhecido: " + arquivo);
            }
            double escala = Math.min(1.0, Math.min(1200.0 / original.getWidth(), 800.0 / original.getHeight()));
            int largura = Math.max(1, (int) Math.round(original.getWidth() * escala));
            int altura = Math.max(1, (int) Math.round(original.getHeight() * escala));
            BufferedImage redimensionada = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = redimensionada.createGraphics();
            graphics.setColor(java.awt.Color.WHITE);
            graphics.fillRect(0, 0, largura, altura);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(original, 0, 0, largura, altura, null);
            graphics.dispose();

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
            if (!writers.hasNext()) {
                throw new IOException("Não há codificador JPEG disponível");
            }
            ImageWriter writer = writers.next();
            try (ImageOutputStream output = ImageIO.createImageOutputStream(bytes)) {
                writer.setOutput(output);
                ImageWriteParam params = writer.getDefaultWriteParam();
                params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                params.setCompressionQuality(0.75f);
                writer.write(null, new IIOImage(redimensionada, null, null), params);
            } finally {
                writer.dispose();
            }
            FotoHospedagemDTO foto = new FotoHospedagemDTO();
            foto.setConteudo(bytes.toByteArray());
            return foto;
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível preparar a foto " + arquivo, e);
        }
    }

    private static FotoHospedagemDTO fotoFallback() {
        FotoHospedagemDTO foto = new FotoHospedagemDTO();
        foto.setConteudo(Base64.getDecoder()
            .decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/l1sAAAAASUVORK5CYII="));
        return foto;
    }

    private static TransferDTO transfer(String percurso, BigDecimal valor) {
        TransferDTO transfer = new TransferDTO();
        transfer.setPrestador("Transfer Exemplo");
        transfer.setTipo(TipoTransfer.PRIVATIVO);
        transfer.setLocalizador("TR-" + valor.intValue());
        transfer.setOrigem(percurso.startsWith("Aeroporto") ? "Aeroporto de Lisboa" : "Hotel Central Lisboa");
        transfer.setDestino(percurso.startsWith("Aeroporto") ? "Hotel Central Lisboa" : "Aeroporto de Lisboa");
        transfer.setDataHora(
            percurso.startsWith("Aeroporto") ? DATA_PARTIDA.atTime(12, 0) : DATA_PARTIDA.plusDays(8).atTime(7, 0));
        transfer.setFusoHorario("Europe/Lisbon");
        transfer.setPassageiros(2);
        transfer.setObservacoes(percurso);
        transfer.setValor(valor);
        transfer.setRegrasAlteracao(
            "Exemplo: alteração sem custo até 24 horas antes; depois, taxa de R$ 50,00, sujeita à disponibilidade. Confirmar regra real do prestador.");
        transfer.setRegrasCancelamento(
            "Exemplo: cancelamento sem custo até 24 horas antes; de 24 a 6 horas, retenção de 50%; menos de 6 horas ou no-show, retenção integral. Regra demonstrativa.");
        return transfer;
    }

    private static AluguelVeiculoDTO aluguel(String localizador, BigDecimal valor) {
        AluguelVeiculoDTO aluguel = new AluguelVeiculoDTO();
        aluguel.setLocadora(LocadoraVeiculo.LOCALIZA);
        aluguel.setCategoria(CategoriaVeiculo.COMPACTO);
        aluguel.setCondutores(List.of("Joana Exemplo"));
        aluguel.setLocalizador(localizador);
        aluguel.setLocalRetirada("Aeroporto de Lisboa");
        aluguel.setLocalDevolucao("Aeroporto do Porto");
        aluguel.setCoberturas("Proteção básica e contra terceiros");
        aluguel.setCondicoes("Caução no cartão, quilometragem livre");
        aluguel.setObservacoes("Levar carteira de motorista válida.");
        aluguel.setRetirada(DATA_PARTIDA.plusDays(2).atTime(14, 0));
        aluguel.setDevolucao(DATA_PARTIDA.plusDays(5).atTime(10, 0));
        aluguel.setFusoHorarioRetirada("Europe/Lisbon");
        aluguel.setFusoHorarioDevolucao("Europe/Lisbon");
        aluguel.setValor(valor);
        aluguel.setRegrasAlteracao(
            "Exemplo: alteração sem custo até 48 horas antes, sujeita à disponibilidade e diferença de tarifa.");
        aluguel.setRegrasCancelamento(
            "Exemplo: cancelamento sem custo até 48 horas antes; depois, cobrança de uma diária (R$ 300,00); no-show conforme termos da locadora. Confirmar condições reais e caução.");
        return aluguel;
    }

    private static SeguroViagemDTO seguro(ViajanteDTO... viajantes) {
        SeguroViagemDTO seguro = new SeguroViagemDTO();
        seguro.setSeguradora("Seguradora Exemplo");
        seguro.setPlano("Europa Essencial");
        seguro.setResumoCobertura("Cobertura médica, bagagem e assistência");
        seguro.setNumeroApolice("POL-001");
        seguro.setInicioVigencia(DATA_PARTIDA);
        seguro.setFimVigencia(DATA_PARTIDA.plusDays(8));
        seguro.setValor(new BigDecimal("120.00"));
        seguro.setViajantesCobertos(List.of(viajantes));
        seguro.setRegrasAlteracao("Exemplo: correção de dados até o início da vigência, sujeita à seguradora.");
        seguro.setRegrasCancelamento(
            "Exemplo: cancelamento antes da vigência com restituição integral em até 7 dias; após o início, sem restituição salvo previsão da apólice. Confirmar condições reais.");
        return seguro;
    }

    private static ESimDTO esim() {
        ESimDTO esim = new ESimDTO();
        esim.setOperadora("Conecta Europa");
        esim.setPlano("10 GB Europa");
        esim.setFranquiaDados("10 GB");
        esim.setCobertura("Portugal, Espanha e França");
        esim.setDuracaoDias(10);
        esim.setInstrucoesInstalacao("Instalar antes do embarque e ativar ao chegar.");
        esim.setCodigosAtivacao(List.of("LPA:1$SM-DP+$TESTE-001", "LPA:1$SM-DP+$TESTE-002"));
        esim.setQuantidade(2);
        esim.setRegrasAlteracao("Exemplo: alteração de dados do plano antes da ativação, sujeita à operadora.");
        esim.setRegrasCancelamento(
            "Exemplo: cancelamento integral antes da emissão do QR code; depois da emissão/ativação, sem reembolso. Confirmar termos reais da operadora.");
        esim.setValor(new BigDecimal("60.00"));
        return esim;
    }

    private static ViajanteDTO viajante(String nome, String documento, LocalDate nascimento) {
        ViajanteDTO viajante = new ViajanteDTO();
        viajante.setNome(nome);
        viajante.setTipoDocumento(TipoDocumentoViajante.CPF);
        viajante.setDocumento(documento);
        viajante.setDataNascimento(nascimento);
        return viajante;
    }

    private static CidadeDTO paisCidade(String nome, String estado, String nomePais, String siglaPais) {
        PaisDTO pais = new PaisDTO();
        pais.setNome(nomePais);
        pais.setSigla(siglaPais);
        CidadeDTO dto = new CidadeDTO();
        dto.setNome(nome);
        dto.setEstado(estado);
        dto.setPais(pais);
        return dto;
    }

    private static CidadeDTO cidade(String nome, String estado) {
        PaisDTO pais = new PaisDTO();
        pais.setNome("Brasil");
        pais.setSigla("BR");
        CidadeDTO dto = new CidadeDTO();
        dto.setNome(nome);
        dto.setEstado(estado);
        dto.setPais(pais);
        return dto;
    }
}
