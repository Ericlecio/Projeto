package com.carbigdata.avaliacao_backend.repository;

import com.carbigdata.avaliacao_backend.domain.FotoOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FotoOcorrenciaRepository extends JpaRepository<FotoOcorrencia, Long> {
    List<FotoOcorrencia> findByOcorrenciaCodOcorrencia(Long codOcorrencia);
}