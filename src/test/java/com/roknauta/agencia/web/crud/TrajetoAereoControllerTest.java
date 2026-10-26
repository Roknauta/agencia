package com.roknauta.agencia.web.crud;

import com.roknauta.agencia.dto.documento.OrcamentoDTO;
import com.roknauta.agencia.dto.documento.TrajetoAereoDTO;
import com.roknauta.agencia.service.documento.OrcamentoService;
import com.roknauta.agencia.service.documento.TrajetoAereoService;
import com.roknauta.agencia.service.documento.VooService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TrajetoAereoControllerTest {

    private final TrajetoAereoService service = mock(TrajetoAereoService.class);
    private final TrajetoAereoController controller = new TrajetoAereoController(service,
        mock(OrcamentoService.class), mock(VooService.class));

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
}
