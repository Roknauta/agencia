package com.roknauta.agencia.service.mapper;

import com.roknauta.agencia.domain.Cliente;
import com.roknauta.agencia.dto.ClienteDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    ClienteDTO toDTO(Cliente entity);

    Cliente toEntity(ClienteDTO dto);

    void updateEntity(ClienteDTO dto, @MappingTarget Cliente entity);

    @Named("clienteReference")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nome", source = "nome")
    ClienteDTO toClienteReference(Cliente cliente);
}
