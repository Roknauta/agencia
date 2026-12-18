package com.roknauta.agencia.domain.documento;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.roknauta.agencia.domain.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public abstract class Servico extends EntidadeBase {

    @Column(name = "valorTotal", precision = 19, scale = 2)
    private BigDecimal valor;
    @Column(precision = 19, scale = 2)
    private BigDecimal desconto;
    @Column(length = 3)
    @Enumerated(EnumType.STRING)
    private Moeda moeda = Moeda.BRL;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(name = "servico_taxas", joinColumns = @JoinColumn(name = "servico_id"),
        inverseJoinColumns = @JoinColumn(name = "taxa_id"))
    private List<Taxa> taxas = new ArrayList<>();
    @Column(columnDefinition = "clob")
    private String regrasAlteracao;
    @Column(columnDefinition = "clob")
    private String regrasCancelamento;
    @Column(columnDefinition = "clob")
    private String reembolso;
    @Column(columnDefinition = "clob")
    private String observacoes;
}
