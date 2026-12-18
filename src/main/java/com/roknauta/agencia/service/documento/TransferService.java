package com.roknauta.agencia.service.documento;

import java.util.List;

import com.roknauta.agencia.domain.documento.Orcamento;
import com.roknauta.agencia.domain.documento.Transfer;
import com.roknauta.agencia.dto.documento.TransferDTO;
import com.roknauta.agencia.repository.documento.OrcamentoRepository;
import com.roknauta.agencia.repository.documento.TransferRepository;
import com.roknauta.agencia.service.crud.CrudService;
import com.roknauta.agencia.service.mapper.TransferMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;

@Service
public class TransferService implements CrudService<TransferDTO> {

    private final TransferRepository repository;
    private final TransferMapper mapper;
    private final OrcamentoRepository orcamentoRepository;
    private final ServicoTaxaService servicoTaxaService;

    public TransferService(TransferRepository repository, TransferMapper mapper,
        OrcamentoRepository orcamentoRepository, ServicoTaxaService servicoTaxaService) {
        this.repository = repository;
        this.mapper = mapper;
        this.orcamentoRepository = orcamentoRepository;
        this.servicoTaxaService = servicoTaxaService;
    }

    @Transactional(readOnly = true)
    public TransferDTO buscarPorId(Long id) {
        return repository.findById(id).map(mapper::toDTO)
            .orElseThrow(() -> new IllegalArgumentException("Transfer não encontrado."));
    }

    @Override
    @Transactional(readOnly = true)
    public TransferDTO findById(Long id) {
        return buscarPorId(id);
    }

    @Transactional(readOnly = true)
    public List<TransferDTO> buscar(TransferDTO filtro) {
        String texto = StringUtils.defaultString(StringUtils.trimToNull(filtro.getPrestador()));
        return repository.buscar(texto).stream().map(mapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransferDTO> find(TransferDTO filtro) {
        return buscar(filtro);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransferDTO> findAll() {
        return repository.findAll().stream().map(mapper::toDTO).toList();
    }

    @Override
    @Transactional
    public TransferDTO save(TransferDTO dto) {
        return salvar(dto);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Transfer não encontrado.");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Long findIdByTransfer(Long id) {
        return orcamentoRepository.findByTransferId(id).map(Orcamento::getId)
            .orElseThrow(() -> new IllegalArgumentException("Transfer não está vinculado a um orçamento."));
    }

    @Transactional
    public TransferDTO salvar(TransferDTO dto) {
        Transfer entidade;
        if (dto.getId() == null) {
            entidade = mapper.toEntity(dto);
        } else {
            entidade = repository.findById(dto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transfer não encontrado."));
            mapper.updateEntity(dto, entidade);
        }
        servicoTaxaService.resolver(dto, entidade);
        return mapper.toDTO(repository.save(entidade));
    }

    @Transactional(readOnly = true)
    public List<TransferDTO> findByOrcamento(Long idOrcamento) {
        return orcamentoRepository.findById(idOrcamento)
            .map(orcamento -> orcamento.getTransfers().stream().map(mapper::toDTO).toList()).orElse(List.of());
    }

    @Transactional
    public TransferDTO salvarNoOrcamento(Long idOrcamento, TransferDTO dto) {
        Orcamento orcamento = orcamentoRepository.findById(idOrcamento)
            .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
        servicoTaxaService.validarMoedaOrcamento(List.of(dto), orcamento.getMoeda());
        Transfer transfer;
        if (dto.getId() == null) {
            transfer = mapper.toEntity(dto);
            orcamento.getTransfers().add(transfer);
        } else {
            transfer = orcamento.getTransfers().stream().filter(item -> dto.getId().equals(item.getId())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Transfer não pertence ao orçamento."));
            mapper.updateEntity(dto, transfer);
        }
        servicoTaxaService.resolver(dto, transfer);
        orcamentoRepository.save(orcamento);
        return mapper.toDTO(transfer);
    }

    @Transactional
    public void excluirDoOrcamento(Long idOrcamento, Long idTransfer) {
        Orcamento orcamento = orcamentoRepository.findById(idOrcamento)
            .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
        if (!orcamento.getTransfers().removeIf(item -> idTransfer.equals(item.getId()))) {
            throw new IllegalArgumentException("Transfer não pertence ao orçamento.");
        }
        orcamentoRepository.save(orcamento);
    }
}
