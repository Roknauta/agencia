package com.roknauta.agencia.repository.documento;

import java.util.List;

import com.roknauta.agencia.domain.documento.Emissao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmissaoRepository extends JpaRepository<Emissao, Long> {

    boolean existsByContratoId(Long contratoId);

    @Query("""
        select e from Emissao e left join e.cliente cliente
        where (:numero = '' or lower(e.numero) like lower(concat('%', :numero, '%')))
          and (:clienteId is null or cliente.id = :clienteId)
        """)
    List<Emissao> buscar(@Param("numero") String numero, @Param("clienteId") Long clienteId);
}
