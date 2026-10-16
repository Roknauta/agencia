package com.roknauta.agencia.repository.documento;

import java.util.List;

import com.roknauta.agencia.domain.documento.Contrato;
import com.roknauta.agencia.domain.documento.StatusContrato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {

    boolean existsByOrcamentoId(Long orcamentoId);

    @Query("""
        select e from Contrato e left join e.cliente cliente
        where (:numero = '' or lower(e.numero) like lower(concat('%', :numero, '%')))
          and (:clienteId is null or cliente.id = :clienteId)
          and (:orcamentoId is null or e.orcamento.id = :orcamentoId)
        """)
    List<Contrato> buscar(@Param("numero") String numero, @Param("clienteId") Long clienteId,
        @Param("orcamentoId") Long orcamentoId);

    @Query("""
        select c from Contrato c left join c.cliente cliente
        where c.status = :status
          and (:texto = '' or lower(c.numero) like lower(concat('%', :texto, '%'))
            or lower(cliente.nome) like lower(concat('%', :texto, '%'))
            or lower(cliente.cpf) like lower(concat('%', :texto, '%')))
          and not exists (select e.id from Emissao e where e.contrato.id = c.id)
        """)
    List<Contrato> buscarDisponiveisParaEmissao(@Param("texto") String texto, @Param("status") StatusContrato status);

    @Query("select contrato from Contrato contrato where (:numero is null or lower(contrato.numero) like lower(concat('%', :numero, '%')))")
    List<Contrato> findByNumero(@Param("numero") String numero);
}
