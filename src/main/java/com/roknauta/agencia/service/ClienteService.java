package com.roknauta.agencia.service;

import java.util.List;

import com.roknauta.agencia.domain.Cliente;
import com.roknauta.agencia.dto.ClienteDTO;
import com.roknauta.agencia.repository.ClienteRepository;
import com.roknauta.agencia.service.crud.CrudServiceBase;
import com.roknauta.agencia.service.mapper.ClienteMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class ClienteService extends CrudServiceBase<Cliente, ClienteDTO> {

    private final ClienteRepository repository;
    private final ClienteMapper mapper;

    public ClienteService(ClienteRepository repository, ClienteMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    protected JpaRepository<Cliente, Long> getRepository() {
        return repository;
    }

    @Override
    protected ClienteDTO toDTO(Cliente entity) {
        return mapper.toDTO(entity);
    }

    @Override
    protected Cliente toEntity(ClienteDTO dto) {
        return mapper.toEntity(dto);
    }

    @Override
    protected void updateEntity(ClienteDTO dto, Cliente entity) {
        mapper.updateEntity(dto, entity);
    }

    @Override
    public List<ClienteDTO> find(ClienteDTO filtro) {
        String nome = StringUtils.defaultString(StringUtils.trimToNull(filtro.getNome()));
        String cpf = StringUtils.defaultString(StringUtils.trimToNull(filtro.getCpf()));
        String email = StringUtils.defaultString(StringUtils.trimToNull(filtro.getEmail()));
        String telefone = StringUtils.defaultString(StringUtils.trimToNull(filtro.getTelefone()));
        String endereco = StringUtils.defaultString(StringUtils.trimToNull(filtro.getEndereco()));
        return repository.buscar(nome, cpf, email, telefone, endereco).stream().map(mapper::toDTO).toList();
    }

    public List<ClienteDTO> findByTexto(String texto) {
        String filtro = StringUtils.defaultString(StringUtils.trimToNull(texto));
        return repository.buscarPorTexto(filtro).stream().map(mapper::toDTO).toList();
    }
}
