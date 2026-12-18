package com.roknauta.agencia.dto;

import java.util.ArrayList;
import java.util.List;

import com.roknauta.agencia.domain.documento.FormaPagamento;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AgenciaDTO extends BaseDTO {

    private CidadeDTO cidade;
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String endereco;
    private String email;
    private String telefone;
    private String representante;
    private String cadastur;
    private String horario;
    private String urgencia;
    private List<FormaPagamento> formasPagamentoAceitas = new ArrayList<>();
    private String banco;
    private String codigoBanco;
    private String agenciaBancaria;
    private String contaBancaria;
    private String tipoConta;
    private String titularConta;
    private String documentoTitularConta;
    private String chavePix;
    private String avisoPagamento;
}
