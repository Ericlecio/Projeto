package com.carbigdata.avaliacao_backend.service;

import com.carbigdata.avaliacao_backend.domain.*;
import com.carbigdata.avaliacao_backend.dto.ClienteDTO;
import com.carbigdata.avaliacao_backend.dto.EnderecoDTO;
import com.carbigdata.avaliacao_backend.dto.FotoOcorrenciaDTO;
import com.carbigdata.avaliacao_backend.dto.OcorrenciaDTO;
import com.carbigdata.avaliacao_backend.exception.BusinessException;
import com.carbigdata.avaliacao_backend.exception.ResourceNotFoundException;
import com.carbigdata.avaliacao_backend.repository.FotoOcorrenciaRepository;
import com.carbigdata.avaliacao_backend.repository.OcorrenciaRepository;
import com.carbigdata.avaliacao_backend.repository.specification.OcorrenciaSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final FotoOcorrenciaRepository fotoOcorrenciaRepository;
    private final ClienteService clienteService;
    private final EnderecoService enderecoService;
    private final StorageService storageService;

    @Value("${minio.url}")
    private String minioUrl;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Transactional
    public OcorrenciaDTO registrarOcorrencia(OcorrenciaDTO dto, List<MultipartFile> fotos) {
        if (fotos == null || fotos.isEmpty()) {
            throw new BusinessException("É obrigatório enviar pelo menos uma foto de evidência.");
        }

        ClienteDTO clienteSalvo = clienteService.salvar(dto.getCliente());
        EnderecoDTO enderecoSalvo = enderecoService.salvar(dto.getEndereco());

        Cliente cliente = Cliente.builder().codCliente(clienteSalvo.getCodCliente()).build();
        Endereco endereco = Endereco.builder().codEndereco(enderecoSalvo.getCodEndereco()).build();

        Ocorrencia ocorrencia = Ocorrencia.builder()
                .cliente(cliente)
                .endereco(endereco)
                .dataOcorrencia(dto.getDataOcorrencia() != null ? dto.getDataOcorrencia() : LocalDateTime.now())
                .status(StatusOcorrencia.ATIVA)
                .build();

        Ocorrencia ocorrenciaSalva = ocorrenciaRepository.save(ocorrencia);

        List<FotoOcorrenciaDTO> fotosSalvas = new ArrayList<>();

        for (MultipartFile foto : fotos) {
            String hashArquivo = storageService.uploadFoto(foto);

            FotoOcorrencia fotoOcorrencia = FotoOcorrencia.builder()
                    .ocorrencia(ocorrenciaSalva)
                    .pathBucket(hashArquivo)
                    .hash(hashArquivo)
                    .build();

            FotoOcorrencia salva = fotoOcorrenciaRepository.save(fotoOcorrencia);

            fotosSalvas.add(FotoOcorrenciaDTO.builder()
                    .codFotoOcorrencia(salva.getCodFotoOcorrencia())
                    .dataCriacao(salva.getDataCriacao())
                    .urlFoto(hashArquivo)
                    .build());
        }

        dto.setCodOcorrencia(ocorrenciaSalva.getCodOcorrencia());
        dto.setStatus(ocorrenciaSalva.getStatus());
        dto.setCliente(clienteSalvo);
        dto.setEndereco(enderecoSalvo);
        dto.setFotos(fotosSalvas);

        return dto;
    }

    public Page<OcorrenciaDTO> listarOcorrencias(
            String nome, String cpf, LocalDate data, String cidade, Pageable pageable) {

        Page<Ocorrencia> pagina = ocorrenciaRepository.findAll(
                OcorrenciaSpecs.comFiltros(nome, cpf, data, cidade),
                pageable
        );

        return pagina.map(ocorrencia -> {
            ClienteDTO clienteDTO = ClienteDTO.builder()
                    .codCliente(ocorrencia.getCliente().getCodCliente())
                    .nome(ocorrencia.getCliente().getNome())
                    .cpf(ocorrencia.getCliente().getCpf())
                    .build();

            EnderecoDTO enderecoDTO = EnderecoDTO.builder()
                    .codEndereco(ocorrencia.getEndereco().getCodEndereco())
                    .cidade(ocorrencia.getEndereco().getCidade())
                    .estado(ocorrencia.getEndereco().getEstado())
                    .build();

            List<FotoOcorrenciaDTO> fotosDTO = fotoOcorrenciaRepository
                    .findByOcorrenciaCodOcorrencia(ocorrencia.getCodOcorrencia())
                    .stream()
                    .map(f -> FotoOcorrenciaDTO.builder()
                            .codFotoOcorrencia(f.getCodFotoOcorrencia())
                            .dataCriacao(f.getDataCriacao())
                            .urlFoto(minioUrl + "/" + bucketName + "/" + f.getHash())
                            .build()
                    ).toList();

            return OcorrenciaDTO.builder()
                    .codOcorrencia(ocorrencia.getCodOcorrencia())
                    .cliente(clienteDTO)
                    .endereco(enderecoDTO)
                    .dataOcorrencia(ocorrencia.getDataOcorrencia())
                    .status(ocorrencia.getStatus())
                    .fotos(fotosDTO)
                    .build();
        });
    }

    @Transactional
    public OcorrenciaDTO finalizarOcorrencia(Long id) {
        Ocorrencia ocorrencia = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com o ID: " + id));

        if (ocorrencia.getStatus() == StatusOcorrencia.FINALIZADA) {
            throw new BusinessException("Esta ocorrência já está finalizada e não pode ser alterada.");
        }

        ocorrencia.setStatus(StatusOcorrencia.FINALIZADA);
        Ocorrencia ocorrenciaSalva = ocorrenciaRepository.save(ocorrencia);

        // Mapeando os dados completos para retornar
        ClienteDTO clienteDTO = ClienteDTO.builder()
                .codCliente(ocorrenciaSalva.getCliente().getCodCliente())
                .nome(ocorrenciaSalva.getCliente().getNome())
                .cpf(ocorrenciaSalva.getCliente().getCpf())
                .build();

        EnderecoDTO enderecoDTO = EnderecoDTO.builder()
                .codEndereco(ocorrenciaSalva.getEndereco().getCodEndereco())
                .cidade(ocorrenciaSalva.getEndereco().getCidade())
                .estado(ocorrenciaSalva.getEndereco().getEstado())
                .build();

        List<FotoOcorrenciaDTO> fotosDTO = fotoOcorrenciaRepository
                .findByOcorrenciaCodOcorrencia(ocorrenciaSalva.getCodOcorrencia())
                .stream()
                .map(f -> FotoOcorrenciaDTO.builder()
                        .codFotoOcorrencia(f.getCodFotoOcorrencia())
                        .dataCriacao(f.getDataCriacao())
                        .urlFoto(minioUrl + "/" + bucketName + "/" + f.getHash())
                        .build()
                ).toList();

        return OcorrenciaDTO.builder()
                .codOcorrencia(ocorrenciaSalva.getCodOcorrencia())
                .cliente(clienteDTO)
                .endereco(enderecoDTO)
                .dataOcorrencia(ocorrenciaSalva.getDataOcorrencia())
                .status(ocorrenciaSalva.getStatus())
                .fotos(fotosDTO)
                .build();
    }
}