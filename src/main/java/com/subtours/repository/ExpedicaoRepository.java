package com.subtours.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.subtours.model.Expedicao;

public interface ExpedicaoRepository extends JpaRepository<Expedicao, Long>, ExpedicaoRepositoryCustom {

    boolean existsByCodExped(String codExped);

//--------------- Consulta expedição selecionada, incluindo participantes e seus papéis
    @Query("Select ex From Expedicao ex Left Join Fetch ex.participacoes p Left Join Fetch p.pessoa Where ex.id = :id")
    Optional<Expedicao> buscarPorIdComParticipantes(@Param("id") Long id);

//---------------- Busca PDF da autorização ambiental da expedição
    @Query("Select e.autorizAmbiental.pdfAssinado From Expedicao e Where e.idExped = :id")
    Optional<byte[]> buscarPdfAutorizacao(@Param("id") Long id);

//---------------- Busca mapa do plano de segurança da expedição
    @Query("Select e.planoSeguranca.mapa From Expedicao e Where e.idExped = :id")
    Optional<byte[]> buscarMapaPlanoSeguranca(@Param("id") Long id);

//---------------- Busca arquivo completo do relatório da expedição
    @Query("Select e.relatorio.arqCompleto From Expedicao e Where e.idExped = :id")
    Optional<byte[]> buscarArquivoRelatorio(@Param("id") Long id);
}
