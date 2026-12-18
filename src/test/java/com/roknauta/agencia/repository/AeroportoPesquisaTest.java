package com.roknauta.agencia.repository;

import java.time.LocalDate;
import java.time.LocalTime;

import com.roknauta.agencia.domain.Aeroporto;
import com.roknauta.agencia.domain.Cidade;
import com.roknauta.agencia.domain.CompanhiaAerea;
import com.roknauta.agencia.domain.Pais;
import com.roknauta.agencia.domain.documento.Voo;
import com.roknauta.agencia.dto.AeroportoDTO;
import com.roknauta.agencia.dto.documento.VooDTO;
import com.roknauta.agencia.service.AeroportoService;
import com.roknauta.agencia.service.documento.VooService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"agencia.hsql.enabled=false", "spring.datasource.url=jdbc:hsqldb:mem:documento_viagem",
    "spring.jpa.hibernate.ddl-auto=create-drop"})
@Transactional
class AeroportoPesquisaTest {

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private AeroportoService aeroportoService;
    @Autowired
    private VooService vooService;

    @Test
    void pesquisaAeroportosPorNomeOuIataEFiltraVoosPorOrigemEDestino() {
        Pais pais = new Pais();
        pais.setNome("País de teste de aeroportos");
        entityManager.persist(pais);
        Cidade cidade = new Cidade();
        cidade.setNome("Cidade de teste");
        cidade.setPais(pais);
        entityManager.persist(cidade);
        Aeroporto origem = aeroporto("Terminal Alfa", "ZXA", cidade);
        Aeroporto destino = aeroporto("Terminal Beta", "ZXB", cidade);
        Aeroporto terceiro = aeroporto("Terminal Gama", "ZZC", cidade);
        CompanhiaAerea companhia = new CompanhiaAerea();
        companhia.setNome("Companhia de teste");
        companhia.setPais(pais);
        entityManager.persist(companhia);
        Voo ida = voo("TST001", companhia, origem, destino);
        voo("TST002", companhia, destino, origem);
        voo("TST003", companhia, origem, terceiro);
        entityManager.flush();
        entityManager.clear();

        assertThat(aeroportoService.findByNomeOuCodigoIata(" zxa ")).extracting(AeroportoDTO::getId)
            .containsExactly(origem.getId());
        assertThat(aeroportoService.findByNomeOuCodigoIata("zx")).extracting(AeroportoDTO::getId)
            .containsExactly(origem.getId(), destino.getId());
        assertThat(aeroportoService.findByNomeOuCodigoIata("beta")).extracting(AeroportoDTO::getId)
            .containsExactly(destino.getId());
        assertThat(aeroportoService.findByNomeOuCodigoIata("")).extracting(AeroportoDTO::getId).contains(origem.getId(),
            destino.getId(), terceiro.getId());
        assertThat(aeroportoService.findByNomeOuCodigoIata("inexistente")).isEmpty();

        VooDTO filtro = new VooDTO();
        filtro.setOrigem(aeroportoService.findByNomeOuCodigoIata("ZXA").getFirst());
        filtro.setDestino(aeroportoService.findByNomeOuCodigoIata("ZXB").getFirst());
        assertThat(vooService.find(filtro)).extracting(VooDTO::getId).containsExactly(ida.getId());
    }

    private Aeroporto aeroporto(String nome, String iata, Cidade cidade) {
        Aeroporto aeroporto = new Aeroporto();
        aeroporto.setNome(nome);
        aeroporto.setCodigoIata(iata);
        aeroporto.setCidadeAtendida(cidade);
        entityManager.persist(aeroporto);
        return aeroporto;
    }

    private Voo voo(String numero, CompanhiaAerea companhia, Aeroporto origem, Aeroporto destino) {
        Voo voo = new Voo();
        voo.setNumero(numero);
        voo.setCompanhiaAerea(companhia);
        voo.setOrigem(origem);
        voo.setDestino(destino);
        voo.setDataReferencia(LocalDate.of(2027, 5, 10));
        voo.setPartida(LocalTime.of(8, 0));
        voo.setChegada(LocalTime.of(10, 0));
        entityManager.persist(voo);
        return voo;
    }
}
