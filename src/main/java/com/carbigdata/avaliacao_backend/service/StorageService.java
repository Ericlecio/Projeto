package com.carbigdata.avaliacao_backend.service;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public String uploadFoto(MultipartFile arquivo) {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Bucket '{}' criado com sucesso.", bucketName);
            }

            String extensao = arquivo.getOriginalFilename().substring(arquivo.getOriginalFilename().lastIndexOf("."));
            String hashNomeArquivo = UUID.randomUUID().toString() + extensao;

            InputStream inputStream = arquivo.getInputStream();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(hashNomeArquivo)
                            .stream(inputStream, arquivo.getSize(), -1)
                            .contentType(arquivo.getContentType())
                            .build()
            );

            log.info("Foto '{}' enviada com sucesso para o bucket '{}'.", hashNomeArquivo, bucketName);
            return hashNomeArquivo;

        } catch (Exception e) {
            log.error("Erro ao fazer upload da foto para o Min.io", e);
            throw new RuntimeException("Erro ao fazer upload da foto: " + e.getMessage());
        }
    }
}