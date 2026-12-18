package com.roknauta.agencia.web.jasper.documento.comum;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class TrajetoAereoRelatorioDTOTest {

    @Test
    void deveEliminarApenasReservasComAsTresInformacoesIguaisSemRemoverVoos() {
        TrajetoAereoRelatorioDTO trajeto = new TrajetoAereoRelatorioDTO();
        trajeto.setVoos(List.of(voo("CIA A", "ABC123", "ECONOMICA"), voo("CIA A", "ABC123", "ECONOMICA"),
            voo("CIA A", "ABC123", "EXECUTIVA"), voo("CIA A", "XYZ456", "ECONOMICA"),
            voo("CIA B", "ABC123", "ECONOMICA"), voo("CIA A", "ABC123", "ECONOMICA")));

        assertEquals(List.of(new ReservaAereaRelatorioDTO("CIA A", "ABC123", "ECONOMICA"),
            new ReservaAereaRelatorioDTO("CIA A", "ABC123", "EXECUTIVA"),
            new ReservaAereaRelatorioDTO("CIA A", "XYZ456", "ECONOMICA"),
            new ReservaAereaRelatorioDTO("CIA B", "ABC123", "ECONOMICA")), trajeto.getReservasAereas());
        assertEquals(6, trajeto.getVoos().size());
    }

    private VooRelatorioDTO voo(String companhia, String localizador, String cabine) {
        VooRelatorioDTO voo = new VooRelatorioDTO();
        voo.setCompanhia(new CompanhiaAereaRelatorioDTO(companhia));
        voo.setLocalizador(localizador);
        voo.setCabine(cabine);
        return voo;
    }
}
