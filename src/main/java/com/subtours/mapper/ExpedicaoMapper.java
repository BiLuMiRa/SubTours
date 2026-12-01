package com.subtours.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.subtours.dto.ExpedicaoRequestDTO;
import com.subtours.dto.ExpedicaoResponseDTO;
import com.subtours.model.Caverna;
import com.subtours.model.Expedicao;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExpedicaoMapper {

    private final ModelMapper modelMapper;

    public Expedicao toEntity(ExpedicaoRequestDTO dto, Caverna caverna) {
        Expedicao expedicao = modelMapper.map(dto, Expedicao.class);
        expedicao.setCaverna(caverna);
        if (expedicao.getCancelEmerg() == null) {
            expedicao.setCancelEmerg(false);
        }
        return expedicao;
    }

    public void updateEntityFromDto(ExpedicaoRequestDTO dto, Expedicao entity, Caverna caverna) {
        modelMapper.map(dto, entity);
        entity.setCaverna(caverna);
    }

    public ExpedicaoResponseDTO toResponseDTO(Expedicao entity) {
        ExpedicaoResponseDTO dto = modelMapper.map(entity, ExpedicaoResponseDTO.class);

        if (entity.getCaverna() != null) {
            dto.setIdCaverna(entity.getCaverna().getIdCaverna());
            dto.setNomeCaverna(entity.getCaverna().getNomeCaverna());
        }

        dto.setPossuiPlanoSeguranca(entity.getPlanoSeguranca() != null);
        dto.setPossuiAutorizacaoAmbiental(entity.getAutorizAmbiental() != null);
        dto.setPossuiRelatorio(entity.getRelatorio() != null);

        return dto;
    }
}