package com.subtours.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.subtours.dto.Caverna.CavernaRequestDTO;
import com.subtours.dto.Caverna.CavernaResponseDTO;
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
        String codigo = dto.codCadAmbiental().strip();
        if (cavernaRepository.existsByCodCadAmbientalIgnoreCase(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ja existe uma caverna com esse codigo ambiental: " + codigo);
        }

        Caverna caverna = cavernaMapper.toEntity(dto);
        Caverna salva = cavernaRepository.save(caverna);
        return cavernaMapper.toResponseDTO(salva);
    }

    @Transactional(readOnly = true)
    public Page<CavernaResponseDTO> listar(Pageable pageable) {
        return cavernaRepository.findAll(pageable).map(cavernaMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public CavernaResponseDTO buscarPorId(Long id) {
        Caverna caverna = buscarEntidade(id);
        return cavernaMapper.toResponseDTO(caverna);
    }

    @Transactional
    public CavernaResponseDTO atualizar(Long id, CavernaRequestDTO dto) {
        Caverna caverna = buscarEntidade(id);
        String codigo = dto.codCadAmbiental().strip();

        if (cavernaRepository.existsByCodCadAmbientalIgnoreCaseAndIdCavernaNot(codigo, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Outro registro ja utiliza o codigo ambiental: " + codigo);
        }

        cavernaMapper.updateEntityFromDTO(dto, caverna);
        Caverna atualizada = cavernaRepository.save(caverna);
        return cavernaMapper.toResponseDTO(atualizada);
    }

    @Transactional
    public void remover(Long id) {
        Caverna caverna = buscarEntidade(id);
        if (caverna.getSetores() != null && !caverna.getSetores().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Nao e possivel excluir a caverna pois existem setores de pesquisa vinculados.");
        }
        cavernaRepository.delete(caverna);
    }

    private Caverna buscarEntidade(Long id) {
        return cavernaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Caverna nao encontrada para o ID: " + id));
    }
}
