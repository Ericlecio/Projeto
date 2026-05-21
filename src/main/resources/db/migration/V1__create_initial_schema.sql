-- Tabela de Cliente
CREATE TABLE cliente (
                         cod_cliente BIGSERIAL PRIMARY KEY,
                         nme_cliente VARCHAR(255) NOT NULL,
                         dta_nascimento DATE NOT NULL,
                         nro_cpf VARCHAR(14) UNIQUE NOT NULL,
                         dta_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de Endereço
CREATE TABLE endereco (
                          cod_endereco BIGSERIAL PRIMARY KEY,
                          nme_logradouro VARCHAR(255) NOT NULL,
                          nme_bairro VARCHAR(255) NOT NULL,
                          nro_cep VARCHAR(10) NOT NULL,
                          nme_cidade VARCHAR(255) NOT NULL,
                          nme_estado VARCHAR(2) NOT NULL
);

-- Tabela de Ocorrência
CREATE TABLE ocorrencia (
                            cod_ocorrencia BIGSERIAL PRIMARY KEY,
                            cod_cliente BIGINT NOT NULL,
                            cod_endereco BIGINT NOT NULL,
                            dta_ocorrencia TIMESTAMP NOT NULL,
                            sta_ocorrencia VARCHAR(20) NOT NULL, -- ATIVA ou FINALIZADA
                            CONSTRAINT fk_ocorrencia_cliente FOREIGN KEY (cod_cliente) REFERENCES cliente (cod_cliente),
                            CONSTRAINT fk_ocorrencia_endereco FOREIGN KEY (cod_endereco) REFERENCES endereco (cod_endereco)
);

-- Tabela de Foto da Ocorrência
CREATE TABLE foto_ocorrencia (
                                 cod_foto_ocorrencia BIGSERIAL PRIMARY KEY,
                                 cod_ocorrencia BIGINT NOT NULL,
                                 dta_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 dsc_path_bucket VARCHAR(500) NOT NULL,
                                 dsc_hash VARCHAR(255) NOT NULL,
                                 CONSTRAINT fk_foto_ocorrencia_ocorrencia FOREIGN KEY (cod_ocorrencia) REFERENCES ocorrencia (cod_ocorrencia)
);