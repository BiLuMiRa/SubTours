package com.subtours.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.subtours.model.Expedicao;
import com.subtours.repository.ExpedicaoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ArquivoExpedicaoService {

    private final ExpedicaoRepository expedicaoRepository;

    @Transactional
    public void salvarPdfAutorizacao(Long idExpedicao, byte[] arquivo) {
        validarArquivo(arquivo);
        Expedicao expedicao = buscarExpedicao(idExpedicao);
        if (expedicao.getAutorizAmbiental() == null) {
            throw documentoAusente("autorização ambiental");
        }
        expedicao.getAutorizAmbiental().setPdfAssinado(arquivo);
    }

    @Transactional(readOnly = true)
    public byte[] obterPdfAutorizacao(Long idExpedicao) {
        Expedicao expedicao = buscarExpedicao(idExpedicao);
        if (expedicao.getAutorizAmbiental() == null
                || expedicao.getAutorizAmbiental().getPdfAssinado() == null) {
            throw documentoAusente("PDF da autorização ambiental");
        }
        return expedicao.getAutorizAmbiental().getPdfAssinado();
    }

    @Transactional
    public void salvarMapaPlano(Long idExpedicao, byte[] arquivo) {
        validarArquivo(arquivo);
        Expedicao expedicao = buscarExpedicao(idExpedicao);
        if (expedicao.getPlanoSeguranca() == null) {
            throw documentoAusente("plano de segurança");
        }
        expedicao.getPlanoSeguranca().setMapa(arquivo);
    }

    @Transactional(readOnly = true)
    public byte[] obterMapaPlano(Long idExpedicao) {
        Expedicao expedicao = buscarExpedicao(idExpedicao);
        if (expedicao.getPlanoSeguranca() == null || expedicao.getPlanoSeguranca().getMapa() == null) {
            throw documentoAusente("mapa do plano de segurança");
        }
        return expedicao.getPlanoSeguranca().getMapa();
    }

    @Transactional
    public void salvarArquivoRelatorio(Long idExpedicao, byte[] arquivo) {
        validarArquivo(arquivo);
        Expedicao expedicao = buscarExpedicao(idExpedicao);
        if (expedicao.getRelatorio() == null) {
            throw documentoAusente("relatório");
        }
        expedicao.getRelatorio().setArqCompleto(arquivo);
    }

    @Transactional(readOnly = true)
    public byte[] obterArquivoRelatorio(Long idExpedicao) {
        Expedicao expedicao = buscarExpedicao(idExpedicao);
        if (expedicao.getRelatorio() == null || expedicao.getRelatorio().getArqCompleto() == null) {
            throw documentoAusente("arquivo do relatório");
        }
        return expedicao.getRelatorio().getArqCompleto();
    }

    private Expedicao buscarExpedicao(Long idExpedicao) {
        return expedicaoRepository.findById(idExpedicao)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Expedição não encontrada para o ID: " + idExpedicao));
    }

    private void validarArquivo(byte[] arquivo) {
        if (arquivo == null || arquivo.length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O arquivo enviado está vazio.");
        }
    }

    private ResponseStatusException documentoAusente(String documento) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND,
                "A expedição não possui " + documento + " cadastrado.");
    }
}
