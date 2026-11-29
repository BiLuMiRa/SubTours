package com.subtours.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import com.subtours.repository.CavernaRepository;
import com.subtours.repository.ExpedicaoRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class CargaInicial implements CommandLineRunner {

    private final CavernaRepository cavernaRepository;
    private final ExpedicaoRepository expedicaoRepository;
    // Injete aqui os demais repositórios necessários (Pessoa, Equipamento, etc.)

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Evita duplicar dados se o banco já estiver populado (ddl-auto=update)
        
        // if (cavernaRepository.count() > 0) {
        //     return;
        // }

        // Cole aqui a lógica de criação dos objetos da sua antiga CargaInicial,
        // trocando os 'em.persist(obj)' por 'repository.save(obj)'
    }
}