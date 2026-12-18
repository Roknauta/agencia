package com.roknauta.agencia.web.crud;

import com.roknauta.agencia.dto.documento.HospedagemDTO;
import com.roknauta.agencia.dto.documento.OrcamentoDTO;
import com.roknauta.agencia.service.documento.HospedagemService;
import com.roknauta.agencia.service.documento.OrcamentoService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServicoControllerBaseTest {

    private final HospedagemService service = mock(HospedagemService.class);
    private final HospedagemController controller = new HospedagemController(service, mock(OrcamentoService.class)) {

        @Override
        public String pageTitle() {
            return "Hospedagem";
        }

        @Override
        protected void addInfoMessage(String messageKey, Object... arguments) {}
    };

    @Test
    void salvaServicoComOrcamentoSelecionadoSemEventoAjax() {
        controller.novo();
        HospedagemDTO formulario = controller.getEditForm();
        OrcamentoDTO orcamento = new OrcamentoDTO();
        orcamento.setId(42L);
        controller.setOrcamento(orcamento);
        when(service.salvarNoOrcamento(42L, formulario)).thenReturn(formulario);
        when(service.findByOrcamento(42L)).thenReturn(List.of(formulario));

        controller.save();

        verify(service).salvarNoOrcamento(42L, formulario);
        assertEquals(List.of(formulario), controller.getResult());
    }

    @Test
    void trocaOrcamentoSelecionado() {
        OrcamentoDTO primeiro = new OrcamentoDTO();
        primeiro.setId(1L);
        controller.setOrcamento(primeiro);
        OrcamentoDTO segundo = new OrcamentoDTO();
        segundo.setId(2L);

        controller.setOrcamento(segundo);

        assertEquals(2L, controller.getIdOrcamento());
    }

    @Test
    void limparSelecaoImpedeSalvarNoOrcamentoAnterior() {
        OrcamentoDTO orcamento = new OrcamentoDTO();
        orcamento.setId(42L);
        controller.setOrcamento(orcamento);

        controller.setOrcamento(null);

        assertNull(controller.getIdOrcamento());
        assertThrows(IllegalArgumentException.class, controller::save);
    }
}
