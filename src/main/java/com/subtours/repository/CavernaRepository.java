package com.subtours.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.subtours.model.Caverna;

public interface CavernaRepository extends JpaRepository<Caverna, Long> {

    boolean existsByCodCadAmbientalIgnoreCase(String codCadAmbiental);

    boolean existsByCodCadAmbientalIgnoreCaseAndIdCavernaNot(String codCadAmbiental, Long idCaverna);
    
    //Busca cavernas acessíveis
    List<Caverna> findByIndAcessoTrue();
    
    //Busca cavernas com inspeção vencida
    List<Caverna> findByUltimaInspBefore(LocalDate data);

}
