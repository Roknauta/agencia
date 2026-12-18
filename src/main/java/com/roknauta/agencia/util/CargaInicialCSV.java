package com.roknauta.agencia.util;

import com.roknauta.agencia.domain.Aeroporto;
import com.roknauta.agencia.domain.Cidade;
import com.roknauta.agencia.domain.Pais;
import com.roknauta.agencia.repository.AeroportoRepository;
import com.roknauta.agencia.repository.CidadeRepository;
import com.roknauta.agencia.repository.PaisRepository;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CargaInicialCSV {

    private static final Path ARQUIVO = Path.of("database", "carga_inicial.csv");
    private static final List<String> CABECALHOS =
        List.of("Pais", "Sigla Pais", "Cidade", "Estado", "Fuso Horario", "Aeroporto", "Codigo Iata");
    private static final CSVFormat FORMATO =
        CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).get();

    private final PaisRepository paisRepository;
    private final CidadeRepository cidadeRepository;
    private final AeroportoRepository aeroportoRepository;

    public CargaInicialCSV(PaisRepository paisRepository, CidadeRepository cidadeRepository,
        AeroportoRepository aeroportoRepository) {
        this.paisRepository = paisRepository;
        this.cidadeRepository = cidadeRepository;
        this.aeroportoRepository = aeroportoRepository;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = IOException.class)
    public Resultado importar() throws IOException {
        Map<String, Pais> paises = new HashMap<>();
        Map<ChaveCidade, Cidade> cidades = new HashMap<>();
        List<String> semDadosDeCidade = new ArrayList<>();
        int aeroportosInseridos = 0;

        try (Reader leitor = Files.newBufferedReader(ARQUIVO, StandardCharsets.UTF_8);
            CSVParser csv = FORMATO.parse(leitor)) {
            if (!CABECALHOS.equals(csv.getHeaderNames())) {
                throw new IOException("Cabeçalho inválido em " + ARQUIVO);
            }

            for (CSVRecord linha : csv) {
                String iata = linha.get("Codigo Iata").toUpperCase(Locale.ROOT);
                if (iata.isBlank()) {
                    continue;
                }

                String sigla = campoObrigatorio(linha, "Sigla Pais").toUpperCase(Locale.ROOT);
                Pais pais = paises.computeIfAbsent(sigla, chave -> obterPais(chave, campoObrigatorio(linha, "Pais")));

                if (aeroportoRepository.existsByCodigoIataIgnoreCase(iata)) {
                    continue;
                }

                String nomeCidade = linha.get("Cidade");
                String fuso = linha.get("Fuso Horario");
                if (nomeCidade.isBlank() || fuso.isBlank()) {
                    semDadosDeCidade.add(iata);
                    continue;
                }

                ZoneId.of(fuso);
                String estado = linha.get("Estado").toUpperCase(Locale.ROOT);
                ChaveCidade chaveCidade = new ChaveCidade(pais.getId(), nomeCidade.toLowerCase(Locale.ROOT), estado);
                Cidade cidade =
                    cidades.computeIfAbsent(chaveCidade, chave -> obterCidade(pais, nomeCidade, estado, fuso));

                Aeroporto aeroporto = new Aeroporto();
                aeroporto.setNome(campoObrigatorio(linha, "Aeroporto"));
                aeroporto.setCodigoIata(iata);
                aeroporto.setCidadeAtendida(cidade);
                aeroportoRepository.save(aeroporto);
                aeroportosInseridos++;
            }
        }

        return new Resultado(aeroportosInseridos, List.copyOf(semDadosDeCidade));
    }

    private Pais obterPais(String sigla, String nome) {
        return paisRepository.findFirstBySiglaIgnoreCaseOrderByIdAsc(sigla).orElseGet(() -> {
            Pais pais = paisRepository.findFirstByNomeIgnoreCaseOrderByIdAsc(nome).orElseGet(Pais::new);
            if (pais.getId() == null) {
                pais.setNome(nome);
            }
            if (pais.getSigla() == null || pais.getSigla().isBlank()) {
                pais.setSigla(sigla);
            }
            return paisRepository.save(pais);
        });
    }

    private Cidade obterCidade(Pais pais, String nome, String estado, String fuso) {
        Cidade cidade = cidadeRepository
            .findFirstByPaisIdAndNomeIgnoreCaseAndEstadoIgnoreCaseOrderByIdAsc(pais.getId(), nome, estado)
            .orElseGet(() -> {
                Cidade nova = new Cidade();
                nova.setPais(pais);
                nova.setNome(nome);
                nova.setEstado(estado);
                return nova;
            });
        if (cidade.getFusoHorario() == null || cidade.getFusoHorario().isBlank()) {
            cidade.setFusoHorario(fuso);
            return cidadeRepository.save(cidade);
        }
        return cidade;
    }

    private static String campoObrigatorio(CSVRecord linha, String campo) {
        String valor = linha.get(campo);
        if (valor.isBlank()) {
            throw new IllegalArgumentException("Campo " + campo + " vazio no registro " + linha.getRecordNumber());
        }
        return valor;
    }

    private record ChaveCidade(Long paisId, String nome, String estado) {}

    public record Resultado(int aeroportosInseridos, List<String> iatasSemDadosDeCidade) {}
}
