package com.carbigdata.avaliacao_backend.dto;

import com.carbigdata.avaliacao_backend.domain.StatusOcorrencia;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OcorrenciaDTO {
    private Long codOcorrencia;
    private ClienteDTO cliente;
    private EnderecoDTO endereco;
    private LocalDateTime dataOcorrencia;
    private StatusOcorrencia status;
    private List<FotoOcorrenciaDTO> fotos;
}