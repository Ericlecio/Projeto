package com.carbigdata.avaliacao_backend.service;

import com.carbigdata.avaliacao_backend.domain.Endereco;
import com.carbigdata.avaliacao_backend.dto.EnderecoDTO;
import com.carbigdata.avaliacao_backend.exception.ResourceNotFoundException;
import com.carbigdata.avaliacao_backend.repository.EnderecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnderecoService {

    private final EnderecoRepository enderecoRepository;

    @Transactional
    public EnderecoDTO salvar(EnderecoDTO dto) {
        Endereco endereco = Endereco.builder()
                .codEndereco(dto.getCodEndereco())
                .logradouro(dto.getLogradouro())
                .bairro(dto.getBairro())
                .cep(dto.getCep())
                .cidade(dto.getCidade())
                .estado(dto.getEstado())
                .build();

        Endereco salvo = enderecoRepository.save(endereco);
        return converterParaDTO(salvo);
    }

    public EnderecoDTO buscarPorId(Long id) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado com o ID: " + id));
        return converterParaDTO(endereco);
    }

    public Page<EnderecoDTO> listarTodos(Pageable pageable) {
        return enderecoRepository.findAll(pageable)
                .map(this::converterParaDTO);
    }

    @Transactional
    public EnderecoDTO atualizar(Long id, EnderecoDTO dto) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado com o ID: " + id));

        endereco.setLogradouro(dto.getLogradouro());
        endereco.setBairro(dto.getBairro());
        endereco.setCep(dto.getCep());
        endereco.setCidade(dto.getCidade());
        endereco.setEstado(dto.getEstado());

        Endereco atualizado = enderecoRepository.save(endereco);
        return converterParaDTO(atualizado);
    }

    @Transactional
    public void deletar(Long id) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado com o ID: " + id));

        enderecoRepository.delete(endereco);
    }

    public EnderecoDTO converterParaDTO(Endereco endereco) {
        return EnderecoDTO.builder()
                .codEndereco(endereco.getCodEndereco())
                .logradouro(endereco.getLogradouro())
                .bairro(endereco.getBairro())
                .cep(endereco.getCep())
                .cidade(endereco.getCidade())
                .estado(endereco.getEstado())
                .build();
    }
}