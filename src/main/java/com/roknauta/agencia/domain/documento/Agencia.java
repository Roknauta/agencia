package com.roknauta.agencia.domain.documento;

import com.roknauta.agencia.domain.EntidadeBase;
import com.roknauta.agencia.domain.Cidade;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Agencia extends EntidadeBase {

    @Column(nullable = false, unique = true, length = 20)
    private String chaveConfiguracao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cidade_id", nullable = false)
    private Cidade cidade;

    @Column(length = 200)
    private String razaoSocial;

    @Column(length = 200)
    private String nomeFantasia;

    @Column(length = 18)
    private String cnpj;

    @Column(length = 500)
    private String endereco;

    @Column(length = 254)
    private String email;

    @Column(length = 30)
    private String telefone;

    @Column(length = 200)
    private String representante;

    @Column(length = 30)
    private String cadastur;

    @Column(length = 500)
    private String horario;

    @Column(length = 200)
    private String urgencia;

    @ElementCollection
    @CollectionTable(name = "agencia_formas_pagamento", joinColumns = @JoinColumn(name = "agencia_id"))
    @Column(name = "forma_pagamento", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    @OrderColumn(name = "ordem")
    private List<FormaPagamento> formasPagamentoAceitas = new ArrayList<>();

    @Column(length = 120)
    private String banco;

    @Column(length = 10)
    private String codigoBanco;

    @Column(length = 20)
    private String agenciaBancaria;

    @Column(length = 30)
    private String contaBancaria;

    @Column(length = 30)
    private String tipoConta;

    @Column(length = 200)
    private String titularConta;

    @Column(length = 18)
    private String documentoTitularConta;

    @Column(length = 200)
    private String chavePix;

    @Column(length = 500)
    private String avisoPagamento;
}
