package com.carbigdata.avaliacao_backend.controller;

import com.carbigdata.avaliacao_backend.dto.OcorrenciaDTO;
import com.carbigdata.avaliacao_backend.service.OcorrenciaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/ocorrencias")
@RequiredArgsConstructor
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;

    // Endpoint de Criação (Recebendo dados + Fotos)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OcorrenciaDTO> registrarOcorrencia(
            @RequestPart("dados") String dadosJson,
            @RequestPart("fotos") List<MultipartFile> fotos) {

        try {

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            OcorrenciaDTO ocorrenciaDTO = objectMapper.readValue(dadosJson, OcorrenciaDTO.class);
            OcorrenciaDTO salva = ocorrenciaService.registrarOcorrencia(ocorrenciaDTO, fotos);
            return ResponseEntity.status(HttpStatus.CREATED).body(salva);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar os dados da ocorrência: " + e.getMessage());
        }
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<OcorrenciaDTO> finalizarOcorrencia(@PathVariable Long id) {
        OcorrenciaDTO ocorrenciaFinalizada = ocorrenciaService.finalizarOcorrencia(id);
        return ResponseEntity.ok(ocorrenciaFinalizada);
    }

    @GetMapping
    public ResponseEntity<org.springframework.data.domain.Page<OcorrenciaDTO>> listarOcorrencias(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String cpf,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate data,
            @RequestParam(required = false) String cidade,
            @org.springframework.data.web.PageableDefault(sort = "dataOcorrencia", direction = org.springframework.data.domain.Sort.Direction.DESC, size = 10) org.springframework.data.domain.Pageable pageable) {

        org.springframework.data.domain.Page<OcorrenciaDTO> page = ocorrenciaService.listarOcorrencias(nome, cpf, data, cidade, pageable);
        return ResponseEntity.ok(page);
    }
}