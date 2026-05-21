package com.carbigdata.avaliacao_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnderecoDTO {
    private Long codEndereco;
    private String logradouro;
    private String bairro;
    private String cep;
    private String cidade;
    private String estado;
}