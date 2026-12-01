package com.subtours.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

        // 1. Testando método padrão do JpaRepository
        long totalExpedicoes = expedicaoRepository.count();
        System.out.println("Total de expedições no banco: " + totalExpedicoes);

        // 2. Testando a consulta dinâmica com Criteria API (sem filtros)
        System.out.println("\n--- Teste Criteria: Sem filtros ---");
        List<Expedicao> todas = expedicaoRepository.buscarComFiltros(null, null, null, null, null);
        System.out.println("Encontradas: " + todas.size());

        // 3. Testando a consulta dinâmica com Criteria API (com filtros)
        System.out.println("\n--- Teste Criteria: Filtrando por situação e orçamento ---");
        List<Expedicao> filtradas = expedicaoRepository.buscarComFiltros(
                situacaoExpedicaoEnum.PLANEJADA,
                null,
                null,
                null,
                new BigDecimal("1000.00")
        );
        System.out.println("Encontradas com filtro: " + filtradas.size());

        // 4. Testando sua @Query customizada (se já houver expedição com ID 1 no banco)
        // expedicaoRepository.buscarPorIdComParticipantes( 1).ifPresentOrElse(
        //     ex -> System.out.println("\nExpedição 1 encontrada: " + ex.getTitulo()),
        //     () -> System.out.println("\nNenhuma expedição com ID 1 encontrada no banco ainda.")
        // );

        System.out.println("=========================================");
    }
}