package com.roknauta.agencia.config;

import com.roknauta.agencia.util.CargaInicialCSV;
import lombok.extern.apachecommons.CommonsLog;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("carga-inicial")
@CommonsLog
public class CargaInicialConfig {

    @Bean
    ApplicationRunner executarCargaInicial(CargaInicialCSV cargaInicialCSV) {
        return args -> {
            log.info("Iniciando");
            var resultado = cargaInicialCSV.importar();
            log.info("Aeroportos inseridos: {}: " + resultado.aeroportosInseridos());
            if (!resultado.iatasSemDadosDeCidade().isEmpty()) {
                log.warn("IATAs pendentes por falta de dados da cidade: {}:" + resultado.iatasSemDadosDeCidade());
            }
        };
    }
}
