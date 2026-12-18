package com.roknauta.agencia.web.crud;

import java.util.List;

import com.roknauta.agencia.dto.ClienteDTO;
import com.roknauta.agencia.service.ClienteService;
import com.roknauta.agencia.web.Msg;
import jakarta.faces.view.ViewScoped;
import org.springframework.stereotype.Component;

@Component("clienteController")
@ViewScoped
public class ClienteController extends CrudControllerBase<ClienteDTO, ClienteService> {

    public ClienteController(ClienteService service) {
        super(service);
    }

    @Override
    public String pageTitle() {
        return Msg.get("cliente");
    }

    public List<ClienteDTO> completeCliente(String texto) {
        return service.findByTexto(texto);
    }
}
