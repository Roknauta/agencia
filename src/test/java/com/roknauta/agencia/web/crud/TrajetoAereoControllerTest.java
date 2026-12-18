package com.roknauta.agencia.web.crud;

import com.roknauta.agencia.dto.documento.OrcamentoDTO;
import com.roknauta.agencia.dto.documento.TrajetoAereoDTO;
import com.roknauta.agencia.dto.documento.TrechoAereoDTO;
import com.roknauta.agencia.dto.documento.VooDTO;
import com.roknauta.agencia.service.documento.OrcamentoService;
import com.roknauta.agencia.service.documento.TrajetoAereoService;
import com.roknauta.agencia.service.documento.VooService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.time.LocalDate;
import java.io.InputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TrajetoAereoControllerTest {

    private final TrajetoAereoService service = mock(TrajetoAereoService.class);
    private final TrajetoAereoController controller =
        new TrajetoAereoController(service, mock(OrcamentoService.class), mock(VooService.class));

    @Test
    void pesquisarConsultaSomenteTrajetosDoOrcamentoSelecionado() {
        OrcamentoDTO orcamento = new OrcamentoDTO();
        orcamento.setId(42L);
        controller.setOrcamento(orcamento);
        List<TrajetoAereoDTO> trajetos = List.of(new TrajetoAereoDTO());
        when(service.findByOrcamento(42L)).thenReturn(trajetos);

        controller.pesquisar();

        assertEquals(trajetos, controller.getResult());
        assertTrue(controller.isPesquisaRealizada());
        verify(service).findByOrcamento(42L);
        verifyNoMoreInteractions(service);
    }

    @Test
    void pesquisarOrcamentoSemTrajetosExibeResultadoVazio() {
        OrcamentoDTO orcamento = new OrcamentoDTO();
        orcamento.setId(42L);
        controller.setOrcamento(orcamento);
        when(service.findByOrcamento(42L)).thenReturn(List.of());

        controller.pesquisar();

        assertTrue(controller.getResult().isEmpty());
        assertTrue(controller.isPesquisaRealizada());
    }

    @Test
    void pesquisarSemOrcamentoLimpaResultadosSemExecutarBuscaGeral() {
        controller.setResult(List.of(new TrajetoAereoDTO()));

        controller.pesquisar();

        assertTrue(controller.getResult().isEmpty());
        assertFalse(controller.isPesquisaRealizada());
        verifyNoInteractions(service);
    }

    @Test
    void selecionarDataPartidaPreencheChegadaPreservandoVooETarifa() {
        TrechoAereoDTO trecho = new TrechoAereoDTO();
        VooDTO voo = new VooDTO();
        voo.setNumero("TEST123");
        trecho.setVoo(voo);
        trecho.setTarifaAerea("Flex");
        LocalDate partida = LocalDate.of(2027, 5, 10);
        trecho.setDataPartida(partida);
        controller.setTrechoForm(trecho);

        controller.dataPartidaSelecionada();

        assertEquals(partida, trecho.getDataChegada());
        assertSame(voo, trecho.getVoo());
        assertEquals("Flex", trecho.getTarifaAerea());

        LocalDate novaPartida = partida.plusDays(1);
        trecho.setDataPartida(novaPartida);
        controller.dataPartidaSelecionada();

        assertEquals(novaPartida, trecho.getDataChegada());
        assertSame(voo, trecho.getVoo());
        assertEquals("Flex", trecho.getTarifaAerea());
    }

    @Test
    void ajaxDaDataPartidaAtualizaSomenteDataChegada() throws Exception {
        try (
            InputStream arquivo = getClass().getResourceAsStream("/META-INF/resources/crud/aereo/inclusao-voo.xhtml")) {
            assertNotNull(arquivo);
            var documento = DocumentBuilderFactory.newDefaultNSInstance().newDocumentBuilder().parse(arquivo);
            var eventos = documento.getElementsByTagNameNS("http://primefaces.org/ui", "ajax");
            Element eventoPartida = null;
            for (int i = 0; i < eventos.getLength(); i++) {
                Element evento = (Element) eventos.item(i);
                if ("#{trajetoAereoController.dataPartidaSelecionada}".equals(evento.getAttribute("listener"))) {
                    eventoPartida = evento;
                    break;
                }
            }
            assertNotNull(eventoPartida);
            assertEquals("@this", eventoPartida.getAttribute("process"));
            assertEquals(":trechoForm:dataChegadaPanel", eventoPartida.getAttribute("update"));
            assertEquals("true", eventoPartida.getAttribute("resetValues"));

            // O alvo do AJAX precisa renderizar um elemento HTML com seu próprio ID.
            var paineis = documento.getElementsByTagNameNS("http://primefaces.org/ui", "outputPanel");
            Element painelChegada = null;
            for (int i = 0; i < paineis.getLength(); i++) {
                Element painel = (Element) paineis.item(i);
                if ("dataChegadaPanel".equals(painel.getAttribute("id"))) {
                    painelChegada = painel;
                    break;
                }
            }
            assertNotNull(painelChegada);
            var campos = painelChegada.getElementsByTagNameNS("jakarta.faces.composite/resources/components", "*");
            assertEquals(1, campos.getLength());
            Element chegada = (Element) campos.item(0);
            assertEquals("datePicker", chegada.getLocalName());
            assertEquals("dataChegada", chegada.getAttribute("id"));
            assertEquals("#{trajetoAereoController.trechoForm.dataChegada}", chegada.getAttribute("value"));
        }
    }
}
