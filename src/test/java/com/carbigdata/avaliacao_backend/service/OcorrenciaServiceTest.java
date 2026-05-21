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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OcorrenciaServiceTest {

    @InjectMocks
    private OcorrenciaService ocorrenciaService;

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @Mock
    private FotoOcorrenciaRepository fotoOcorrenciaRepository;

    @Mock
    private ClienteService clienteService;

    @Mock
    private EnderecoService enderecoService;

    @Mock
    private StorageService storageService;

    private Ocorrencia ocorrenciaMock;
    private ClienteDTO clienteDTOMock;
    private EnderecoDTO enderecoDTOMock;
    private OcorrenciaDTO ocorrenciaDTOMock;
    private FotoOcorrencia fotoOcorrenciaMock;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(ocorrenciaService, "minioUrl", "http://localhost:9000");
        ReflectionTestUtils.setField(ocorrenciaService, "bucketName", "carbigdata-fotos");

        clienteDTOMock = ClienteDTO.builder().codCliente(1L).nome("João Silva").cpf("12345678900").build();
        enderecoDTOMock = EnderecoDTO.builder().codEndereco(1L).cidade("Recife").estado("PE").build();

        ocorrenciaDTOMock = OcorrenciaDTO.builder()
                .cliente(clienteDTOMock)
                .endereco(enderecoDTOMock)
                .dataOcorrencia(LocalDateTime.now())
                .build();

        Cliente cliente = Cliente.builder().codCliente(1L).nome("João Silva").cpf("12345678900").build();
        Endereco endereco = Endereco.builder().codEndereco(1L).cidade("Recife").estado("PE").build();

        ocorrenciaMock = Ocorrencia.builder()
                .codOcorrencia(1L)
                .cliente(cliente)
                .endereco(endereco)
                .dataOcorrencia(LocalDateTime.now())
                .status(StatusOcorrencia.ATIVA)
                .build();

        fotoOcorrenciaMock = FotoOcorrencia.builder()
                .codFotoOcorrencia(1L)
                .ocorrencia(ocorrenciaMock)
                .hash("hash-falso-123")
                .pathBucket("hash-falso-123")
                .dataCriacao(LocalDateTime.now())
                .build();
    }

    // TESTES DE REGISTRO (CADASTRO)
    @Test
    @DisplayName("Deve lançar exceção se tentar registrar ocorrência sem fotos")
    void deveLancarExcecaoAoRegistrarSemFotos() {
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            ocorrenciaService.registrarOcorrencia(ocorrenciaDTOMock, new ArrayList<>());
        });

        assertEquals("É obrigatório enviar pelo menos uma foto de evidência.", exception.getMessage());
    }

    @Test
    @DisplayName("Deve registrar uma nova ocorrência e salvar imagens com sucesso")
    void deveRegistrarOcorrenciaComUpload() {
        MultipartFile fotoMock = mock(MultipartFile.class);
        List<MultipartFile> fotos = List.of(fotoMock);

        when(clienteService.salvar(any())).thenReturn(clienteDTOMock);
        when(enderecoService.salvar(any())).thenReturn(enderecoDTOMock);
        when(ocorrenciaRepository.save(any(Ocorrencia.class))).thenReturn(ocorrenciaMock);
        when(storageService.uploadFoto(any(MultipartFile.class))).thenReturn("hash-falso-123");
        when(fotoOcorrenciaRepository.save(any(FotoOcorrencia.class))).thenReturn(fotoOcorrenciaMock);

        OcorrenciaDTO resultado = ocorrenciaService.registrarOcorrencia(ocorrenciaDTOMock, fotos);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getCodOcorrencia());
        assertEquals(StatusOcorrencia.ATIVA, resultado.getStatus());
        assertFalse(resultado.getFotos().isEmpty());

        verify(clienteService, times(1)).salvar(any());
        verify(enderecoService, times(1)).salvar(any());
        verify(ocorrenciaRepository, times(1)).save(any());
        verify(storageService, times(1)).uploadFoto(any());
        verify(fotoOcorrenciaRepository, times(1)).save(any());
    }

    // TESTES DE FINALIZAÇÃO (REGRA DE NEGÓCIO)
    @Test
    @DisplayName("Deve finalizar uma ocorrência ATIVA com sucesso")
    void deveFinalizarOcorrenciaComSucesso() {
        // Arrange
        ocorrenciaMock.setStatus(StatusOcorrencia.ATIVA);
        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrenciaMock));
        when(ocorrenciaRepository.save(any(Ocorrencia.class))).thenReturn(ocorrenciaMock);
        when(fotoOcorrenciaRepository.findByOcorrenciaCodOcorrencia(1L)).thenReturn(List.of(fotoOcorrenciaMock));

        OcorrenciaDTO resultado = ocorrenciaService.finalizarOcorrencia(1L);

        assertEquals(StatusOcorrencia.FINALIZADA, resultado.getStatus());
        verify(ocorrenciaRepository, times(1)).save(ocorrenciaMock);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar finalizar ocorrência que já está FINALIZADA")
    void deveLancarExcecaoAoFinalizarOcorrenciaJaFinalizada() {
        ocorrenciaMock.setStatus(StatusOcorrencia.FINALIZADA);
        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrenciaMock));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            ocorrenciaService.finalizarOcorrencia(1L);
        });

        assertEquals("Esta ocorrência já está finalizada e não pode ser alterada.", exception.getMessage());
        verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao tentar finalizar uma ocorrência que não existe")
    void deveLancarExcecaoAoFinalizarOcorrenciaInexistente() {
        when(ocorrenciaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            ocorrenciaService.finalizarOcorrencia(99L);
        });
    }

    // TESTES DE LISTAGEM
    @Test
    @DisplayName("Deve retornar uma página de ocorrências formatadas com fotos")
    void deveListarOcorrenciasPaginadas() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<Ocorrencia> paginaMocada = new PageImpl<>(List.of(ocorrenciaMock));

        // Mock do repositório aceitando a Specification e o Pageable
        when(ocorrenciaRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(paginaMocada);
        when(fotoOcorrenciaRepository.findByOcorrenciaCodOcorrencia(1L)).thenReturn(List.of(fotoOcorrenciaMock));

        Page<OcorrenciaDTO> resultado = ocorrenciaService.listarOcorrencias(null, null, null, null, pageable);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("http://localhost:9000/carbigdata-fotos/hash-falso-123", resultado.getContent().get(0).getFotos().get(0).getUrlFoto());

        verify(ocorrenciaRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }
}