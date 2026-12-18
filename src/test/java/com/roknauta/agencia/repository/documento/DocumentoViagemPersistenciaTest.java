package com.roknauta.agencia.repository.documento;

import java.math.BigDecimal;

import com.roknauta.agencia.domain.documento.Contrato;
import com.roknauta.agencia.domain.documento.Emissao;
import com.roknauta.agencia.domain.documento.Hospedagem;
import com.roknauta.agencia.domain.documento.Orcamento;
import com.roknauta.agencia.domain.documento.Servico;
import com.roknauta.agencia.domain.documento.Taxa;
import com.roknauta.agencia.domain.documento.TipoTaxa;
import com.roknauta.agencia.domain.documento.Transfer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"agencia.hsql.enabled=false", "spring.datasource.url=jdbc:hsqldb:mem:documento_viagem",
    "spring.jpa.hibernate.ddl-auto=create-drop"})
@Transactional
class DocumentoViagemPersistenciaTest {

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private OrcamentoRepository orcamentoRepository;

    @Test
    void gravaServicosPorEtapaEReordenaAposRemoverUmItem() {
        Orcamento orcamento = new Orcamento();
        orcamento.setNumero("ORC-TESTE");
        Transfer primeiro = transfer("Primeiro");
        Transfer cotado = transfer("Cotado");
        orcamento.getTransfers().add(primeiro);
        orcamento.getTransfers().add(cotado);
        entityManager.persist(orcamento);

        Contrato contrato = new Contrato();
        contrato.setNumero("CON-TESTE");
        contrato.setOrcamento(orcamento);
        Transfer contratado = transfer("Contratado");
        contrato.getTransfers().add(contratado);
        entityManager.persist(contrato);

        Emissao emissao = new Emissao();
        emissao.setNumero("EMI-TESTE");
        emissao.setContrato(contrato);
        Transfer emitido = transfer("Emitido");
        emissao.getTransfers().add(emitido);
        entityManager.persist(emissao);

        entityManager.flush();
        entityManager.clear();

        assertThat(jdbc.queryForList("select id from documento_viagem", Long.class))
            .containsExactlyInAnyOrder(orcamento.getId(), contrato.getId(), emissao.getId());
        assertVinculo(cotado, orcamento.getId(), 1);
        assertVinculo(contratado, contrato.getId(), 0);
        assertVinculo(emitido, emissao.getId(), 0);
        assertThat(orcamentoRepository.findByTransferId(cotado.getId()).map(Orcamento::getId))
            .contains(orcamento.getId());
        assertThat(orcamentoRepository.findByTransferId(contratado.getId())).isEmpty();

        Orcamento recarregado = entityManager.find(Orcamento.class, orcamento.getId());
        assertThat(recarregado.getTransfers()).extracting(Transfer::getId).containsExactly(primeiro.getId(),
            cotado.getId());
        recarregado.getTransfers().removeFirst();
        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.find(Transfer.class, primeiro.getId())).isNull();
        assertVinculo(cotado, orcamento.getId(), 0);
        assertVinculo(contratado, contrato.getId(), 0);
        assertVinculo(emitido, emissao.getId(), 0);
    }

    @Test
    void consultaTiposDiferentesPelaEntidadeServico() {
        TipoTaxa tipoTaxa = new TipoTaxa();
        tipoTaxa.setNome("Taxa de teste");
        entityManager.persist(tipoTaxa);

        Taxa taxa = new Taxa();
        taxa.setTipoTaxa(tipoTaxa);
        taxa.setValor(new BigDecimal("15.00"));

        Transfer transfer = transfer("Prestador");
        transfer.getTaxas().add(taxa);
        Hospedagem hospedagem = new Hospedagem();
        hospedagem.setRegrasCancelamento("Cancelamento até a véspera");

        Orcamento orcamento = new Orcamento();
        orcamento.setNumero("ORC-SERVICOS");
        orcamento.getTransfers().add(transfer);
        orcamento.getHospedagens().add(hospedagem);
        entityManager.persist(orcamento);
        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.createQuery("select s from Servico s", Servico.class).getResultList())
            .extracting(Servico::getId).containsExactlyInAnyOrder(transfer.getId(), hospedagem.getId());
        assertThat(transfer.getId()).isNotEqualTo(hospedagem.getId());
        assertThat(entityManager.find(Transfer.class, transfer.getId()).getTaxas()).extracting(Taxa::getId)
            .containsExactly(taxa.getId());
        assertThat(entityManager.find(Hospedagem.class, hospedagem.getId()).getRegrasCancelamento())
            .isEqualTo("Cancelamento até a véspera");

        Orcamento recarregado = entityManager.find(Orcamento.class, orcamento.getId());
        recarregado.getTransfers().clear();
        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.find(Servico.class, transfer.getId())).isNull();
        assertThat(entityManager.find(Taxa.class, taxa.getId())).isNull();
        assertThat(entityManager.find(Orcamento.class, orcamento.getId()).getHospedagens())
            .extracting(Hospedagem::getId).containsExactly(hospedagem.getId());
    }

    private Transfer transfer(String prestador) {
        Transfer transfer = new Transfer();
        transfer.setPrestador(prestador);
        return transfer;
    }

    private void assertVinculo(Transfer transfer, Long documentoId, int ordem) {
        assertThat(
            jdbc.queryForObject("select documento_viagem_id from transfer where id = ?", Long.class, transfer.getId()))
            .isEqualTo(documentoId);
        assertThat(jdbc.queryForObject("select ordem from transfer where id = ?", Integer.class, transfer.getId()))
            .isEqualTo(ordem);
    }
}
