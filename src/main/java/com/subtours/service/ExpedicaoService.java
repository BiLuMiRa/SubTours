package com.subtours.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.subtours.dto.ExpedicaoRequestDTO;
import com.subtours.dto.ExpedicaoResponseDTO;
import com.subtours.enums.situacaoExpedicaoEnum;
import com.subtours.mapper.ExpedicaoMapper;
import com.subtours.model.Caverna;
import com.subtours.model.Expedicao;
import com.subtours.repository.CavernaRepository;
import com.subtours.repository.ExpedicaoRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor // Injeta os repositórios e mapper automaticamente via construtor
public class ExpedicaoService {

    private final ExpedicaoRepository expedicaoRepository;
    private final CavernaRepository cavernaRepository;
    private final ExpedicaoMapper mapper;

    @Transactional
    public ExpedicaoResponseDTO criar(ExpedicaoRequestDTO dto) {
        validarRegrasNegocio(dto, null);

        Caverna caverna = cavernaRepository.findById(dto.getIdCaverna())
                .orElseThrow(() -> new EntityNotFoundException("Caverna não encontrada com ID: " + dto.getIdCaverna()));

        Expedicao expedicao = mapper.toEntity(dto, caverna);
        expedicao = expedicaoRepository.save(expedicao);

        return mapper.toResponseDTO(expedicao);
    }

    @Transactional(readOnly = true)
    public Page<ExpedicaoResponseDTO> listarTodas(Pageable pageable) {
        return expedicaoRepository.findAll(pageable)
                .map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ExpedicaoResponseDTO buscarPorId(Long id) {
        Expedicao expedicao = expedicaoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Expedição não encontrada com ID: " + id));
        return mapper.toResponseDTO(expedicao);
    }

    @Transactional(readOnly = true)
    public List<ExpedicaoResponseDTO> buscarComFiltros(
            situacaoExpedicaoEnum situacao,
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            Long idCaverna,
            BigDecimal orcamentoMinimo) {

        return expedicaoRepository.buscarComFiltros(situacao, dataInicio, dataFim, idCaverna, orcamentoMinimo)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @Transactional
    public ExpedicaoResponseDTO atualizar(Long id, ExpedicaoRequestDTO dto) {
        Expedicao expedicao = expedicaoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Expedição não encontrada com ID: " + id));

        validarRegrasNegocio(dto, expedicao);

        Caverna caverna = cavernaRepository.findById(dto.getIdCaverna())
                .orElseThrow(() -> new EntityNotFoundException("Caverna não encontrada com ID: " + dto.getIdCaverna()));

        mapper.updateEntityFromDto(dto, expedicao, caverna);
        expedicao = expedicaoRepository.save(expedicao);

        return mapper.toResponseDTO(expedicao);
    }

    @Transactional
    public void remover(Long id) {
        if (!expedicaoRepository.existsById(id)) {
            throw new EntityNotFoundException("Expedição não encontrada com ID: " + id);
        }
        expedicaoRepository.deleteById(id);
    }

    private void validarRegrasNegocio(ExpedicaoRequestDTO dto, Expedicao expedicaoExistente) {
        //Verifica unicidade do código da expedição
        boolean codigoMudou = expedicaoExistente == null 
                || !expedicaoExistente.getCodExped().equalsIgnoreCase(dto.getCodExped());
        
        if (codigoMudou && expedicaoRepository.existsByCodExped(dto.getCodExped())) {
            throw new IllegalArgumentException("Já existe uma expedição cadastrada com o código: " + dto.getCodExped());
        }

        //Data de término não pode ser anterior ao início
        if (dto.getTermino().isBefore(dto.getInicio())) {
            throw new IllegalArgumentException("A data de término não pode ser anterior à data de início.");
        }

        //Custo não pode ultrapassar o orçamento previsto
        if (dto.getCusto().compareTo(dto.getOrcamento()) > 0) {
            throw new IllegalArgumentException("O custo da expedição não pode ser maior que o orçamento.");
        }
    }
}