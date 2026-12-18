package com.roknauta.agencia.web.converter;

import com.roknauta.agencia.dto.documento.TransferDTO;
import com.roknauta.agencia.service.documento.TransferService;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import org.springframework.stereotype.Component;

@Component("transferConverter")
public class TransferConverter extends CrudConverterBase<TransferDTO, TransferService> {

    public TransferConverter(TransferService service) {
        super(service);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, TransferDTO value) {
        return value == null || value.getId() == null ? "" : value.getId().toString();
    }
}
