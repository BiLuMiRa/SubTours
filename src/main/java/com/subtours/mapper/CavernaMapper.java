package com.subtours.mapper;

import org.springframework.stereotype.Component;

import com.subtours.dto.Caverna.CavernaRequestDTO;
import com.subtours.dto.Caverna.CavernaResponseDTO;
import com.subtours.dto.Caverna.LocalizacaoDTO;
import com.subtours.embeddable.Localizacao;
import com.subtours.model.Caverna;

@Component 
public class CavernaMapper {

    public Caverna toEntity(CavernaRequestDTO cavernaRequestDTO) {
        Localizacao localizacao = new Localizacao();
        localizacao.setLatitude(cavernaRequestDTO.localizacao().latitude());
        localizacao.setLongitude(cavernaRequestDTO.localizacao().longitude());
        localizacao.setDatum(cavernaRequestDTO.localizacao().datum());

        return Caverna.builder()
                .nomeCaverna(cavernaRequestDTO.nomeCaverna().strip())
                .codCadAmbiental(cavernaRequestDTO.codCadAmbiental())
                .municipio(cavernaRequestDTO.municipio())
                .uf(cavernaRequestDTO.uf())
                .altitude(cavernaRequestDTO.altitude())
                .ultimaInsp(cavernaRequestDTO.ultimaInsp())
                .indAcesso(cavernaRequestDTO.indAcesso())
                .extensao(cavernaRequestDTO.extensao())
                .localizacao(localizacao)
                .build();
    }

    public CavernaResponseDTO toResponseDTO(Caverna caverna) {
        LocalizacaoDTO localizacaoDTO = null;
        if (caverna.getLocalizacao() != null) {
            localizacaoDTO = new LocalizacaoDTO(
                caverna.getLocalizacao().getLatitude(), 
                caverna.getLocalizacao().getLongitude(), 
                caverna.getLocalizacao().getDatum());
        }

        return new CavernaResponseDTO(
            caverna.getIdCaverna(),
            caverna.getNomeCaverna(),
            caverna.getCodCadAmbiental(),
            caverna.getMunicipio(),
            caverna.getUf(),
            caverna.getAltitude(),
            caverna.getUltimaInsp(),
            caverna.getIndAcesso(),
            caverna.getExtensao(),
            localizacaoDTO
        );
    }

    public void updateEntityFromDTO(CavernaRequestDTO cavernaRequestDTO, Caverna caverna) {
        caverna.setNomeCaverna(cavernaRequestDTO.nomeCaverna().strip());
        caverna.setCodCadAmbiental(cavernaRequestDTO.codCadAmbiental());
        caverna.setMunicipio(cavernaRequestDTO.municipio());
        caverna.setUf(cavernaRequestDTO.uf());
        caverna.setAltitude(cavernaRequestDTO.altitude());
        caverna.setUltimaInsp(cavernaRequestDTO.ultimaInsp());
        caverna.setIndAcesso(cavernaRequestDTO.indAcesso());
        caverna.setExtensao(cavernaRequestDTO.extensao());

        if (caverna.getLocalizacao() == null) {
            caverna.setLocalizacao(new Localizacao());
        }
        caverna.getLocalizacao().setLatitude(cavernaRequestDTO.localizacao().latitude());
        caverna.getLocalizacao().setLongitude(cavernaRequestDTO.localizacao().longitude());
        caverna.getLocalizacao().setDatum(cavernaRequestDTO.localizacao().datum());
    }
}
