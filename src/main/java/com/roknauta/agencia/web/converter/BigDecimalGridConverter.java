package com.roknauta.agencia.web.converter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.util.Locale;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("bigDecimalGridConverter")
public class BigDecimalGridConverter implements Converter<BigDecimal> {

    private static final Locale LOCALE = Locale.forLanguageTag("pt-BR");

    @Override
    public BigDecimal getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            Object numero = formato().parse(value);
            if (!(numero instanceof BigDecimal decimal)) {
                throw new ParseException("Valor monetário inválido", 0);
            }
            return decimal;
        } catch (ParseException e) {
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Valor inválido. Use o formato brasileiro, por exemplo 1.234,56.", null), e);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, BigDecimal value) {
        return value == null ? "" : formato().format(value);
    }

    private DecimalFormat formato() {
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(LOCALE));
        formato.setParseBigDecimal(true);
        return formato;
    }
}
