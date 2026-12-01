package com.subtours.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import com.subtours.enums.situacaoExpedicaoEnum;
import com.subtours.model.Expedicao;
import com.subtours.repository.ExpedicaoRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class CargaInicial implements CommandLineRunner {

    private final ExpedicaoRepository expedicaoRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("=========================================");
        System.out.println("TESTANDO REPOSITÓRIOS SPRING DATA JPA");
        System.out.println("=========================================");

        long totalExpedicoes = expedicaoRepository.count();
        System.out.println("Total de expedições no banco: " + totalExpedicoes);

        System.out.println("\n--- Teste Criteria: Sem filtros ---");
        List<Expedicao> todas = expedicaoRepository.buscarComFiltros(null, null, null, null, null);
        System.out.println("Encontradas: " + todas.size());

        System.out.println("\n--- Teste Criteria: Filtrando por situação e orçamento ---");
        List<Expedicao> filtradas = expedicaoRepository.buscarComFiltros(
                situacaoExpedicaoEnum.PLANEJADA,
                null,
                null,
                null,
                new BigDecimal("1000.00")
        );
        System.out.println("Encontradas com filtro: " + filtradas.size());

        System.out.println("=========================================");
    }
}
