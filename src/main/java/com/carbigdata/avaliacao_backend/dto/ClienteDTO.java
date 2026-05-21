package com.carbigdata.avaliacao_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteDTO {
    private Long codCliente;
    private String nome;
    private LocalDate dataNascimento;
    private String cpf;
    private LocalDateTime dataCriacao;
}