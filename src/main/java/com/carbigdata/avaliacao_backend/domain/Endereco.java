package com.carbigdata.avaliacao_backend.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "endereco")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Endereco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_endereco")
    private Long codEndereco;

    @Column(name = "nme_logradouro", nullable = false)
    private String logradouro;

    @Column(name = "nme_bairro", nullable = false)
    private String bairro;

    @Column(name = "nro_cep", nullable = false, length = 10)
    private String cep;

    @Column(name = "nme_cidade", nullable = false)
    private String cidade;

    @Column(name = "nme_estado", nullable = false, length = 2)
    private String estado;
}