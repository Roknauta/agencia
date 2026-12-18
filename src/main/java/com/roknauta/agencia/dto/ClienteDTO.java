package com.roknauta.agencia.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ClienteDTO extends BaseDTO {

    private String nome;
    private String cpf;
    private String email;
    private String telefone;
    private String endereco;

    public String autoCompleteLabel() {
        return nome + " - CPF " + cpf;
    }
}
