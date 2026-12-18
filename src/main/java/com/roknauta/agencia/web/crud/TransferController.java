package com.roknauta.agencia.web.crud;

import java.util.List;

import com.roknauta.agencia.domain.documento.TipoTransfer;
import com.roknauta.agencia.dto.documento.TransferDTO;
import com.roknauta.agencia.service.documento.OrcamentoService;
import com.roknauta.agencia.service.documento.TransferService;
import com.roknauta.agencia.web.Msg;
import jakarta.faces.view.ViewScoped;
import org.springframework.stereotype.Component;

@Component("transferController")
@ViewScoped
public class TransferController extends ServicoControllerBase<TransferDTO, TransferService> {

    public TransferController(TransferService service, OrcamentoService orcamentoService) {
        super(service, orcamentoService);
    }

    @Override
    public String pageTitle() {
        return Msg.get("transfer");
    }

    @Override
    public void novo() {
        super.novo();
        editForm = new TransferDTO();
        if (idOrcamento != null) {
            orcamento = orcamentoService.findById(idOrcamento);
        }
    }

    public TipoTransfer[] getTiposTransfer() {
        return TipoTransfer.values();
    }

    @Override
    protected Long localizarOrcamento(Long idServico) {
        return service.findIdByTransfer(idServico);
    }

    @Override
    protected List<TransferDTO> buscarServicosDoOrcamento(Long idOrcamento) {
        return service.findByOrcamento(idOrcamento);
    }

    @Override
    protected TransferDTO salvarNoOrcamento(Long idOrcamento, TransferDTO servico) {
        return service.salvarNoOrcamento(idOrcamento, servico);
    }

    @Override
    protected void excluirDoOrcamento(Long idOrcamento, Long idServico) {
        service.excluirDoOrcamento(idOrcamento, idServico);
    }
}
