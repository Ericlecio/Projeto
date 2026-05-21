package com.carbigdata.avaliacao_backend.repository;

import com.carbigdata.avaliacao_backend.domain.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnderecoRepository extends JpaRepository<Endereco, Long> {
}