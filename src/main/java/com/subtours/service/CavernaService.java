package com.subtours.service;

import org.springframework.data.domain.Page;
import org.springdoc.core.converters.models.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.subtours.dto.Caverna.CavernaRequestDTO;
import com.subtours.dto.Caverna.CavernaResponseDTO;
import com.subtours.exception.ConflitoException;
import com.subtours.exception.RecursoNaoEncontradoException;
import com.subtours.mapper.CavernaMapper;
import com.subtours.model.Caverna;
import com.subtours.repository.CavernaRepository;


@Service 
public class CavernaService {
    
    private final CavernaRepository cavernaRepository;
    private final CavernaMapper cavernaMapper;

    public CavernaService(CavernaRepository repository, CavernaMapper mapper) {
        this.cavernaRepository = repository;
        this.cavernaMapper = mapper;
    }

    @Transactional 
    public CavernaResponseDTO criar(CavernaRequestDTO dto) {
        if (cavernaRepository.existsByCodCadAmbientalIgnoreCase(dto.codCadAmbiental().strip())) {
            throw new ConflitoException("Já existe uma caverna com esse código ambiental: " + dto.codCadAmbiental());
        };
        Caverna caverna  = cavernaMapper.toEntity(dto);
        Caverna salva = cavernaRepository.save(caverna);
        return cavernaMapper.toResponseDTO(salva);
    }

    @Transactional(readOnly = true)
    public Page<CavernaResponseDTO> listar(Pageable pageable) {
        return cavernaRepository.findAll(pageable).map(cavernaMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public CavernaRequestDTO buscarPorId(Long id) {
        Caverna caverna = cavernaRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Caverna não encontrada para o ID: " + id));

    }

    @Transactional
    public CavernaResponseDTO atualizar(Long id, CavernaRequestDTO dto) {
        Caverna caverna = cavernaRepository.findById(id).orElseThrow(
            () -> new RecursoNaoEncontradoException("Caverna não encontrada para o id: " + id)
        );

        if (cavernaRepository.existsByCodCadAmbienntalIgnoreCaseAndIdCavernaNot(dto.codCadAmbiental().strip(), id)) {
            throw new ConflitoException("Outro registro já utiliza o código ambiental " + dto.codCadAmbiental());
        }

        cavernaMapper.updateEntityFromDTO(dto, caverna);
        Caverna atualizada = cavernaRepository.save(caverna);
        return cavernaMapper.toResponseDTO(atualizada);
    }

    @Transactional 
    public void remover(Long id) {
        Caverna caverna = cavernaRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Caverna não encontrada para o ID: " + Id));

        if (caverna.getSetores() != null && !caverna.getSetores().isEmpty()) {
            throw new ConflitoException("Não é possível excluir a caverna  pois existem setores de pesquisa vinculados.");
        }

        cavernaRepository.delete(caverna);
    }


}

