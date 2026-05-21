package com.carbigdata.avaliacao_backend.repository.specification;

import com.carbigdata.avaliacao_backend.domain.Ocorrencia;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class OcorrenciaSpecs {

    public static Specification<Ocorrencia> comFiltros(String nome, String cpf, LocalDate data, String cidade) {
        return (root, query, builder) -> {

            Specification<Ocorrencia> spec = Specification.where((r, q, b) -> b.conjunction());

            if (StringUtils.hasText(nome)) {
                spec = spec.and((r, q, b) -> b.like(b.lower(r.join("cliente").get("nome")), "%" + nome.toLowerCase() + "%"));
            }
            if (StringUtils.hasText(cpf)) {
                spec = spec.and((r, q, b) -> b.equal(r.join("cliente").get("cpf"), cpf));
            }
            if (StringUtils.hasText(cidade)) {
                spec = spec.and((r, q, b) -> b.like(b.lower(r.join("endereco").get("cidade")), "%" + cidade.toLowerCase() + "%"));
            }
            if (data != null) {
                LocalDateTime inicioDoDia = data.atStartOfDay();
                LocalDateTime fimDoDia = data.atTime(LocalTime.MAX);
                spec = spec.and((r, q, b) -> b.between(r.get("dataOcorrencia"), inicioDoDia, fimDoDia));
            }

            return spec.toPredicate(root, query, builder);
        };
    }
}