package com.carbigdata.avaliacao_backend.service;

import com.carbigdata.avaliacao_backend.domain.Cliente;
import com.carbigdata.avaliacao_backend.dto.ClienteDTO;
import com.carbigdata.avaliacao_backend.exception.BusinessException;
import com.carbigdata.avaliacao_backend.exception.ResourceNotFoundException;
import com.carbigdata.avaliacao_backend.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional
    public ClienteDTO salvar(ClienteDTO dto) {
        if (dto.getCodCliente() == null && clienteRepository.findByCpf(dto.getCpf()).isPresent()) {
            throw new BusinessException("Já existe um cliente cadastrado com este CPF.");
        }

        Cliente cliente = Cliente.builder()
                .codCliente(dto.getCodCliente())
                .nome(dto.getNome())
                .cpf(dto.getCpf())
                .dataNascimento(dto.getDataNascimento())
                .build();

        Cliente salvo = clienteRepository.save(cliente);
        return converterParaDTO(salvo);
    }

    public ClienteDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));
        return converterParaDTO(cliente);
    }

    public List<ClienteDTO> listarTodos() {
        return clienteRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public Cliente buscarEntidadePorCpf(String cpf) {
        return clienteRepository.findByCpf(cpf)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o CPF: " + cpf));
    }

    private ClienteDTO converterParaDTO(Cliente cliente) {
        return ClienteDTO.builder()
                .codCliente(cliente.getCodCliente())
                .nome(cliente.getNome())
                .cpf(cliente.getCpf())
                .dataNascimento(cliente.getDataNascimento())
                .dataCriacao(cliente.getDataCriacao())
                .build();
    }

    @Transactional
    public ClienteDTO atualizar(Long id, ClienteDTO dto) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));

        cliente.setNome(dto.getNome());
        cliente.setCpf(dto.getCpf());
        if (dto.getDataNascimento() != null) {
            cliente.setDataNascimento(dto.getDataNascimento());
        }
        Cliente atualizado = clienteRepository.save(cliente);
        return converterParaDTO(atualizado);
    }

    @Transactional
    public void deletar(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));

        clienteRepository.delete(cliente);
    }
}