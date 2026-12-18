package com.roknauta.agencia.web.crud;

import java.util.List;

import com.roknauta.agencia.dto.AeroportoDTO;
import com.roknauta.agencia.service.AeroportoService;
import com.roknauta.agencia.web.Msg;
import org.springframework.stereotype.Component;
import jakarta.faces.view.ViewScoped;


@Component("aeroportoController")
@ViewScoped
public class AeroportoController extends CrudControllerBase<AeroportoDTO, AeroportoService> {

    public AeroportoController(AeroportoService service) {
        super(service);
    }

    @Override
    public String pageTitle() {
        return Msg.get("aeroporto");
    }

    public List<AeroportoDTO> completeAeroporto(String texto) {
        return service.findByNomeOuCodigoIata(texto);
    }
}
