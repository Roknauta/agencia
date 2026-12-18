package com.roknauta.agencia.domain.documento;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoTransfer {

    PRIVATIVO("Privativo"), COMPARTILHADO("Compartilhado");

    private final String descricao;
}
