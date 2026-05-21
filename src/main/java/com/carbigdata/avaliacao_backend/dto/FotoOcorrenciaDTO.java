package com.carbigdata.avaliacao_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FotoOcorrenciaDTO {
    private Long codFotoOcorrencia;
    private LocalDateTime dataCriacao;
    private String urlFoto;
}