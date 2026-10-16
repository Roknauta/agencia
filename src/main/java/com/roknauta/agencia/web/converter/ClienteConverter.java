package com.roknauta.agencia.web.converter;

import com.roknauta.agencia.dto.ClienteDTO;
import com.roknauta.agencia.service.ClienteService;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import org.springframework.stereotype.Component;

@Component("clienteConverter")
public class ClienteConverter extends CrudConverterBase<ClienteDTO, ClienteService> {

    public ClienteConverter(ClienteService service) {
        super(service);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, ClienteDTO value) {
        return value == null || value.getId() == null ? "" : value.getId().toString();
    }
}
