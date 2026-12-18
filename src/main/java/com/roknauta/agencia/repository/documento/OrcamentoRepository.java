package com.roknauta.agencia.repository.documento;

import java.util.List;

import com.roknauta.agencia.domain.documento.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

    @Query("""
        select e from Orcamento e left join e.cliente cliente
        where (:clienteId is null or cliente.id = :clienteId)
          and (:numero = '' or lower(e.numero) like lower(concat('%', :numero, '%')))
          and (:origemId is null or e.origem.id = :origemId)
          and (:destino = '' or lower(e.destino) like lower(concat('%', :destino, '%')))
          and (:inicio is null or e.inicio = :inicio) and (:fim is null or e.fim = :fim)
        """)
    List<Orcamento> buscar(@Param("clienteId") Long clienteId, @Param("numero") String numero,
        @Param("origemId") Long origemId, @Param("destino") String destino, @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim);

    @Query("""
        select e from Orcamento e left join e.cliente cliente
        where (:texto = '' or lower(e.numero) like lower(concat('%', :texto, '%'))
          or lower(cliente.nome) like lower(concat('%', :texto, '%'))
          or lower(cliente.cpf) like lower(concat('%', :texto, '%')))
        order by e.numero
        """)
    List<Orcamento> findByTexto(@Param("texto") String texto);

    @Query("select distinct o from Orcamento o join o.segurosViagem s where s.id = :seguroId")
    java.util.Optional<Orcamento> findBySeguroViagemId(@Param("seguroId") Long seguroId);

    @Query("select distinct o from Orcamento o join o.eSims e where e.id = :eSimId")
    java.util.Optional<Orcamento> findByESimId(@Param("eSimId") Long eSimId);

    @Query("select distinct o from Orcamento o join o.transfers t where t.id = :transferId")
    java.util.Optional<Orcamento> findByTransferId(@Param("transferId") Long transferId);

    @Query("select distinct o from Orcamento o join o.hospedagens h where h.id = :hospedagemId")
    java.util.Optional<Orcamento> findByHospedagemId(@Param("hospedagemId") Long hospedagemId);

    @Query("select distinct o from Orcamento o join o.trajetosAereos t where t.id = :trajetoAereoId")
    java.util.Optional<Orcamento> findByTrajetoAereoId(@Param("trajetoAereoId") Long trajetoAereoId);

}
