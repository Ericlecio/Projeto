package com.carbigdata.avaliacao_backend.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cliente")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_cliente")
    private Long codCliente;

    @Column(name = "nme_cliente", nullable = false)
    private String nome;

    @Column(name = "dta_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Column(name = "nro_cpf", nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(name = "dta_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    // Esse método garante que a data de criação seja preenchida sozinha antes de salvar no banco
    @PrePersist
    public void prePersist() {
        this.dataCriacao = LocalDateTime.now();
    }
}