package com.roknauta.agencia.repository;

import java.util.List;

import com.roknauta.agencia.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query("""
        select cliente
        from Cliente cliente
        where (:nome = '' or lower(cliente.nome) like lower(concat('%', :nome, '%')))
          and (:cpf = '' or lower(cliente.cpf) like lower(concat('%', :cpf, '%')))
          and (:email = '' or lower(cliente.email) like lower(concat('%', :email, '%')))
          and (:telefone = '' or lower(cliente.telefone) like lower(concat('%', :telefone, '%')))
          and (:endereco = '' or lower(cliente.endereco) like lower(concat('%', :endereco, '%')))
        order by cliente.nome
        """)
    List<Cliente> buscar(@Param("nome") String nome, @Param("cpf") String cpf, @Param("email") String email,
        @Param("telefone") String telefone, @Param("endereco") String endereco);

    @Query("""
        select cliente
        from Cliente cliente
        where (:texto = '' or lower(cliente.nome) like lower(concat('%', :texto, '%'))
            or lower(cliente.cpf) like lower(concat('%', :texto, '%'))
            or lower(cliente.email) like lower(concat('%', :texto, '%'))
            or lower(cliente.telefone) like lower(concat('%', :texto, '%'))
            or lower(cliente.endereco) like lower(concat('%', :texto, '%')))
        order by cliente.nome
        """)
    List<Cliente> buscarPorTexto(@Param("texto") String texto);
}
