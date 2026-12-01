package com.subtours.api;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springdoc.core.annotations.ParameterObject;

import com.subtours.dto.ExpedicaoRequestDTO;
import com.subtours.dto.ExpedicaoResponseDTO;
import com.subtours.enums.situacaoExpedicaoEnum;
import com.subtours.service.ArquivoExpedicaoService;
import com.subtours.service.ExpedicaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/expedicoes")
@RequiredArgsConstructor
@Tag(name = "Expedições", description = "Cadastro, consulta e gerenciamento de expedições")
@SecurityRequirement(name = "bearerAuth")
public class ExpedicaoController {

    private final ExpedicaoService service;
    private final ArquivoExpedicaoService arquivoService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Listar expedições paginadas", operationId = "listarExpedicoes")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de expedições retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para consultar expedições")
    })
    public ResponseEntity<Page<ExpedicaoResponseDTO>> listarTodos(
            @ParameterObject @PageableDefault(size = 10, sort = "inicio") Pageable pageable) {
        return ResponseEntity.ok(service.listarTodas(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Buscar expedição por ID", operationId = "buscarExpedicaoPorId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Expedição encontrada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para consultar expedições"),
            @ApiResponse(responseCode = "404", description = "Expedição não encontrada")
    })
    public ResponseEntity<ExpedicaoResponseDTO> buscarExpedicao(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/filtros")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Buscar expedições por filtros", operationId = "buscarExpedicoesPorFiltros",
            description = "Filtra expedições pelos parâmetros informados. Os filtros são opcionais.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Expedições filtradas retornadas com sucesso"),
            @ApiResponse(responseCode = "400", description = "Um ou mais parâmetros possuem formato inválido"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para consultar expedições")
    })
    public ResponseEntity<List<ExpedicaoResponseDTO>> buscarComFiltros(
            @RequestParam(required = false) situacaoExpedicaoEnum situacao,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(required = false) Long idCaverna,
            @RequestParam(required = false) BigDecimal orcamentoMinimo) {

        return ResponseEntity.ok(service.buscarComFiltros(situacao, dataInicio, dataFim, idCaverna, orcamentoMinimo));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Cadastrar expedição", operationId = "criarExpedicao")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Expedição cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para cadastrar expedições")
    })
    public ResponseEntity<ExpedicaoResponseDTO> criarExpedicao(@Valid @RequestBody ExpedicaoRequestDTO dados) {
        ExpedicaoResponseDTO expedicaoSalva = service.criar(dados);

        URI loc = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(expedicaoSalva.getIdExped())
                .toUri();

        return ResponseEntity.created(loc).body(expedicaoSalva);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Atualizar expedição", operationId = "atualizarExpedicao")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Expedição atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para atualizar expedições"),
            @ApiResponse(responseCode = "404", description = "Expedição não encontrada")
    })
    public ResponseEntity<ExpedicaoResponseDTO> atualizarExpedicao(
            @Valid @RequestBody ExpedicaoRequestDTO dados,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Remover expedição", operationId = "removerExpedicao")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Expedição removida com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para remover expedições"),
            @ApiResponse(responseCode = "404", description = "Expedição não encontrada")
    })
    public ResponseEntity<Void> deletarExpedicao(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/{id}/autorizacao/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Enviar o PDF da autorização ambiental da expedição", operationId = "enviarPdfAutorizacao")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "PDF enviado"),
            @ApiResponse(responseCode = "400", description = "Arquivo vazio ou inválido"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para enviar arquivos"),
            @ApiResponse(responseCode = "404", description = "Expedição ou autorização não encontrada"),
            @ApiResponse(responseCode = "413", description = "Arquivo maior que o limite configurado")
    })
    public ResponseEntity<Void> enviarPdfAutorizacao(
            @PathVariable Long id,
            @Parameter(description = "Arquivo PDF da autorização") @RequestPart("arquivo") MultipartFile arquivo)
            throws IOException {
        arquivoService.salvarPdfAutorizacao(id, lerArquivo(arquivo));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/autorizacao/pdf")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Baixar o PDF da autorização ambiental da expedição", operationId = "baixarPdfAutorizacao")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "PDF retornado para download"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para baixar arquivos"),
            @ApiResponse(responseCode = "404", description = "Expedição ou autorização não encontrada")
    })
    public ResponseEntity<byte[]> baixarPdfAutorizacao(@PathVariable Long id) {
        return download(arquivoService.obterPdfAutorizacao(id), "autorizacao-" + id + ".pdf");
    }

    @PutMapping(value = "/{id}/plano-seguranca/mapa", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Enviar o mapa do plano de segurança da expedição", operationId = "enviarMapaPlanoSeguranca")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mapa enviado"),
            @ApiResponse(responseCode = "400", description = "Arquivo vazio ou inválido"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para enviar arquivos"),
            @ApiResponse(responseCode = "404", description = "Expedição ou plano de segurança não encontrado"),
            @ApiResponse(responseCode = "413", description = "Arquivo maior que o limite configurado")
    })
    public ResponseEntity<Void> enviarMapaPlano(
            @PathVariable Long id,
            @Parameter(description = "Arquivo do mapa") @RequestPart("arquivo") MultipartFile arquivo)
            throws IOException {
        arquivoService.salvarMapaPlano(id, lerArquivo(arquivo));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/plano-seguranca/mapa")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Baixar o mapa do plano de segurança da expedição", operationId = "baixarMapaPlanoSeguranca")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mapa retornado para download"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para baixar arquivos"),
            @ApiResponse(responseCode = "404", description = "Expedição ou mapa não encontrado")
    })
    public ResponseEntity<byte[]> baixarMapaPlano(@PathVariable Long id) {
        return download(arquivoService.obterMapaPlano(id), "mapa-expedicao-" + id);
    }

    @PutMapping(value = "/{id}/relatorio/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Enviar o arquivo completo do relatório da expedição", operationId = "enviarArquivoRelatorio")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Arquivo enviado"),
            @ApiResponse(responseCode = "400", description = "Arquivo vazio ou inválido"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para enviar arquivos"),
            @ApiResponse(responseCode = "404", description = "Expedição ou relatório não encontrado"),
            @ApiResponse(responseCode = "413", description = "Arquivo maior que o limite configurado")
    })
    public ResponseEntity<Void> enviarArquivoRelatorio(
            @PathVariable Long id,
            @Parameter(description = "Arquivo do relatório") @RequestPart("arquivo") MultipartFile arquivo)
            throws IOException {
        arquivoService.salvarArquivoRelatorio(id, lerArquivo(arquivo));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/relatorio/arquivo")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Baixar o arquivo completo do relatório da expedição", operationId = "baixarArquivoRelatorio")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Arquivo do relatório retornado para download"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão para baixar arquivos"),
            @ApiResponse(responseCode = "404", description = "Expedição ou relatório não encontrado")
    })
    public ResponseEntity<byte[]> baixarArquivoRelatorio(@PathVariable Long id) {
        return download(arquivoService.obterArquivoRelatorio(id), "relatorio-expedicao-" + id);
    }

    private byte[] lerArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione um arquivo não vazio.");
        }
        try {
            return arquivo.getBytes();
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Não foi possível ler o arquivo enviado.");
        }
    }

    private ResponseEntity<byte[]> download(byte[] arquivo, String nome) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(nome).build().toString())
                .body(arquivo);
    }
}
