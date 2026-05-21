Este projeto consiste na implementação de uma API REST para o gerenciamento de ocorrências, clientes e endereços. A solução atende a todos os requisitos arquiteturais, de segurança e de infraestrutura exigidos, utilizando um ecossistema conteinerizado e orientado a testes.

---

## Tecnologias e Ferramentas Utilizadas

- Java 21 (LTS)
- Spring Boot 3.4+ (Web, Data JPA, Security, Validation)
- PostgreSQL 16 (Persistência relacional)
- Min.io (Armazenamento de objetos compatível com S3)
- Docker e Docker Compose (Orquestração de contêineres)
- Flyway Migrations (Versionamento de banco de dados)
- JWT - JSON Web Token (Autenticação e Autorização)
- JUnit 5 e Mockito (Testes Unitários)

---

## Requisitos Atendidos (Edital)

1. CRUD completo para Cliente, Endereço e Ocorrência.
2. Endpoint de cadastro de ocorrência recebendo dados textuais e upload de imagem via `MultipartFile` na mesma requisição.
3. Endpoint de listagem de ocorrências com paginação, filtros dinâmicos (nome do cliente, CPF, data, cidade) e ordenação ascendente/decrescente.
4. Endpoint de finalização de ocorrência com trava de alteração (regra de negócio estrita).
5. Autenticação JWT com tempo de expiração exato de 30 minutos.
6. Todos os serviços (API, Banco de Dados e Storage) orquestrados via Docker Compose.
7. Banco de dados gerenciado e populado via Flyway.

---

## Arquitetura e Descrição das Classes

O projeto foi estruturado seguindo o padrão de camadas (Layered Architecture), garantindo a separação de responsabilidades, manutenibilidade e facilidade para a criação de testes isolados.

### 1. Camada de Configuração (`config`)

- `ApplicationConfig`: Classe responsável por instanciar os Beans do Spring Security, como o provedor de autenticação e o codificador de senhas (BCrypt).
- `JwtAuthenticationFilter`: Filtro interceptador que extrai o token do cabeçalho de autorização, valida sua assinatura e injeta o usuário no contexto de segurança da requisição.
- `MinioConfig`: Realiza a configuração e instancia o cliente oficial do Min.io utilizando as credenciais fornecidas no ambiente.
- `SecurityConfig`: Configura o filtro do Spring Security, define o comportamento stateless da API e libera rotas públicas (como a de login).

### 2. Camada de Controladores (`controller`)

Recebem as requisições HTTP, delegam o processamento para a camada de serviço e retornam as respostas (HTTP Status e DTOs).

- `AuthController`: Expõe o endpoint de login público que gera o token JWT.
- `ClienteController`: Gerencia os endpoints de CRUD de clientes.
- `EnderecoController`: Gerencia os endpoints de CRUD de endereços.
- `OcorrenciaController`: Possui os verbos POST (criação multipart), GET (listagem paginada/filtrada) e PATCH (finalização da ocorrência).

### 3. Camada de Domínio (`domain`)

Contém as entidades mapeadas diretamente para as tabelas físicas do banco de dados.

- `Cliente`: Entidade com dados pessoais e validação de unicidade de CPF.
- `Endereco`: Entidade com os dados de localização física.
- `Ocorrencia`: Entidade central transacional que relaciona Cliente e Endereço.
- `FotoOcorrencia`: Armazena a referência (hash e path) da imagem salva no Min.io, vinculada a uma Ocorrência.
- `StatusOcorrencia`: Enumerador que define os estados da ocorrência (`ATIVA`, `FINALIZADA`).

### 4. Camada de Transferência de Dados (`dto`)

Objetos criados para isolar o domínio da borda da aplicação, evitando vazamento de dados.

- `ClienteDTO`, `EnderecoDTO`, `FotoOcorrenciaDTO`, `OcorrenciaDTO`: Payloads de saída para visualização das entidades.
- `LoginDTO`: Payload de entrada contendo as credenciais do usuário.
- `TokenDTO`: Payload de saída contendo a string do token JWT e o tipo de autenticação.

### 5. Camada de Exceções (`exception`)

- `BusinessException`: Exceção customizada para interrupções de fluxo de negócio (exemplo: tentativa de alteração de ocorrência já finalizada).
- `ResourceNotFoundException`: Exceção lançada quando consultas por ID não retornam resultados.
- `GlobalExceptionHandler`: Interceptador global (`@RestControllerAdvice`) que captura exceções e as formata em um JSON padronizado.

### 6. Camada de Repositórios (`repository`)

Interfaces que estendem `JpaRepository` para persistência.

- `ClienteRepository`, `EnderecoRepository`, `FotoOcorrenciaRepository`.
- `OcorrenciaRepository`: Repositório central com suporte a paginação.
- `specification` (pacote interno): Contém as lógicas de consultas dinâmicas para atender aos requisitos complexos de filtro na listagem.

### 7. Camada de Serviços (`service`)

Contém a lógica de negócio principal.

- `ClienteService` / `EnderecoService`: Gerenciam as regras específicas de criação e busca de seus respectivos domínios.
- `OcorrenciaService`: Faz o salvamento das entidades relacionadas, lida com o acionamento do `StorageService` para upload das evidências e aplica a regra de negócio que impede a alteração de ocorrências já finalizadas.
- `StorageService`: Encapsula a lógica de conexão S3, responsável por fazer o upload do arquivo físico no Min.io e retornar as credenciais de acesso geradas.
- `TokenService`: Utilitário para a geração criptográfica do token JWT com a validade requerida de 30 minutos.

---

## Como Executar o Projeto (Docker)

A inicialização da infraestrutura e da API é totalmente automatizada, não exigindo instalações locais complexas.

**1.** Clone o repositório em sua máquina.

**2.** Certifique-se de possuir o **Docker** e o **Docker Compose** instalados.

**3.** Na raiz do projeto, execute o comando:

```bash
docker-compose up --build
```

**Isso irá:**

- Iniciar o **PostgreSQL 16** na porta `5432`.
- Iniciar o **Min.io** nas portas `9000` (API S3) e `9001` (Console Web).
  - Acesso ao Console: http://localhost:9001 — User: `admin` | Password: `adminpassword`
- Compilar a aplicação Java via Maven.
- Executar as migrações do **Flyway**, criando e populando as tabelas automaticamente.
- Disponibilizar a **API** na porta `8080`.

---

## Variáveis de Ambiente e Configuração

Todos os parâmetros abaixo já estão pré-configurados no `docker-compose.yml`. Nenhuma configuração manual é necessária para rodar o projeto localmente.

| Variável                     | Descrição                       | Valor configurado                                  |
| ---------------------------- | ------------------------------- | -------------------------------------------------- |
| `SPRING_DATASOURCE_URL`      | URL de conexão com o PostgreSQL | `jdbc:postgresql://postgres-db:5432/carbigdata_db` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco de dados       | `admin`                                            |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco de dados         | `adminpassword`                                    |
| `MINIO_URL`                  | URL base da API do Min.io       | `http://minio-storage:9000`                        |
| `MINIO_ACCESS_KEY`           | Chave de acesso ao storage      | `admin`                                            |
| `MINIO_SECRET_KEY`           | Chave secreta do storage        | `adminpassword`                                    |

---

## Autenticação e Sumário da API

**Base URL:** `http://localhost:8080`

### Credenciais Padrão (Seed do Flyway)

O Flyway injeta automaticamente um usuário administrador no banco de dados durante a inicialização. Utilize estas credenciais no endpoint de login para obter o Token JWT:

| Campo      | Valor      |
| ---------- | ---------- |
| `username` | `admin`    |
| `password` | `admin123` |

**Exemplo de payload para o login:**

```json
{
  "username": "admin",
  "password": "admin123"
}
```

O token retornado expira em **30 minutos** e deve ser enviado no cabeçalho de todas as demais requisições:

```
Authorization: Bearer <seu_token_jwt>
```

---

### Endpoints Principais

Todos os endpoints abaixo (exceto `/api/auth/login`) exigem o cabeçalho `Authorization: Bearer <token>`.

| Método   | Endpoint                          | Auth | Descrição                                                                                                   |
| -------- | --------------------------------- | ---- | ----------------------------------------------------------------------------------------------------------- |
| `POST`   | `/api/auth/login`                 | ❌   | Rota pública. Autentica o usuário e retorna o Token JWT (expira em 30 min).                                 |
| `POST`   | `/api/ocorrencias`                | ✅   | Cadastro de ocorrência via `multipart/form-data`. Campo `dados` (JSON) + campo `fotos` (arquivo de imagem). |
| `GET`    | `/api/ocorrencias`                | ✅   | Listagem paginada de ocorrências com filtros e ordenação dinâmica (ver parâmetros abaixo).                  |
| `PATCH`  | `/api/ocorrencias/{id}/finalizar` | ✅   | Finaliza uma ocorrência pelo ID. Ocorrências já finalizadas retornam erro de negócio.                       |
| `GET`    | `/api/clientes`                   | ✅   | Lista todos os clientes (paginado).                                                                         |
| `POST`   | `/api/clientes`                   | ✅   | Cadastra um novo cliente.                                                                                   |
| `GET`    | `/api/clientes/{id}`              | ✅   | Busca um cliente pelo ID.                                                                                   |
| `PUT`    | `/api/clientes/{id}`              | ✅   | Atualiza os dados de um cliente.                                                                            |
| `DELETE` | `/api/clientes/{id}`              | ✅   | Remove um cliente.                                                                                          |
| `GET`    | `/api/enderecos`                  | ✅   | Lista todos os endereços (paginado).                                                                        |
| `POST`   | `/api/enderecos`                  | ✅   | Cadastra um novo endereço.                                                                                  |
| `PUT`    | `/api/enderecos/{id}`             | ✅   | Atualiza os dados de um endereço.                                                                           |
| `DELETE` | `/api/enderecos/{id}`             | ✅   | Remove um endereço.                                                                                         |

---

### Parâmetros de Filtro e Paginação — `GET /api/ocorrencias`

| Parâmetro   | Tipo        | Descrição                                                          |
| ----------- | ----------- | ------------------------------------------------------------------ |
| `nome`      | `String`    | Filtra pelo nome do cliente (busca parcial, case-insensitive).     |
| `cpf`       | `String`    | Filtra pelo CPF do cliente.                                        |
| `cidade`    | `String`    | Filtra pela cidade da ocorrência.                                  |
| `data`      | `LocalDate` | Filtra pela data da ocorrência. Formato obrigatório: `yyyy-MM-dd`. |
| `page`      | `int`       | Número da página (começa em `0`). Padrão: `0`.                     |
| `size`      | `int`       | Quantidade de registros por página. Padrão: `10`.                  |
| `sort`      | `String`    | Campo de ordenação: `dataOcorrencia` ou `cidade`.                  |
| `direction` | `String`    | Direção da ordenação: `asc` ou `desc`. Padrão: `desc`.             |

**Exemplo de requisição com filtros:**

```
GET /api/ocorrencias?nome=João&cidade=Recife&page=0&size=5&sort=dataOcorrencia&direction=desc
```

---

### Cadastro de Ocorrência — `POST /api/ocorrencias`

Este endpoint utiliza `multipart/form-data` com dois campos:

| Campo   | Tipo   | Descrição                                                   |
| ------- | ------ | ----------------------------------------------------------- |
| `dados` | `Text` | JSON com os dados da ocorrência (cliente, endereço, etc.).  |
| `fotos` | `File` | Arquivo(s) de imagem da evidência. Mínimo de 1 obrigatório. |

> **Atenção:** O envio de pelo menos uma foto é obrigatório. Requisições sem o campo `fotos` retornam erro de negócio com a mensagem: `"É obrigatório enviar pelo menos uma foto de evidência."`

---

## Testando a Aplicação via Postman

Para facilitar a validação de todos os endpoints, a coleção completa do Postman com as requisições configuradas foi exportada e encontra-se no diretório `postman/` na raiz do projeto.

1. Importe o arquivo JSON no seu aplicativo Postman.
2. Execute a requisição **Login** com as credenciais padrão para obter o token JWT.
3. Copie o token retornado e adicione-o na aba **Authorization → Bearer Token** das demais requisições.

---

## Visualização e Acesso ao Banco de Dados (Opcional)

Como o PostgreSQL opera por um protocolo binário próprio, para inspecionar as tabelas e dados populados pelo Flyway, é necessário utilizar um cliente SQL ou a ferramenta de banco de dados da IDE.

### Passos para conexão via IntelliJ IDEA:

1. No canto superior direito da IDE, abra a aba **Database**.
2. Clique no ícone de **+** (New) → **Data Source** → **PostgreSQL**.
3. Preencha os campos com os parâmetros definidos na infraestrutura contêinerizada:
   - **Host:** `localhost`
   - **Port:** `5432`
   - **User:** `admin`
   - **Password:** `adminpassword`
   - **Database:** `carbigdata_db`
4. Se houver um aviso de arquivos de driver ausentes (_Missing driver files_), clique em **Download**.
5. Clique em **Test Connection** para validar o vínculo e, em seguida, em **OK**.

Após a conexão, a árvore de esquemas exibirá o schema `public` com todas as tabelas mapeadas e estruturadas para consultas diretas.

---

## Como Executar os Testes Unitários

A aplicação conta com testes unitários focados na validação das lógicas de negócio cruciais da classe `OcorrenciaService`, construídos com **JUnit 5** e **Mockito**. Eles rodam de forma completamente isolada, sem dependência dos contêineres do Docker.

### Cenários cobertos pela suíte de testes:

| Cenário                                           | Resultado Esperado                                                           |
| ------------------------------------------------- | ---------------------------------------------------------------------------- |
| Registrar ocorrência **sem nenhuma foto**         | Lança `BusinessException` com mensagem obrigatória                           |
| Registrar ocorrência com foto válida              | Salva entidade, faz upload no Min.io e retorna DTO com status `ATIVA`        |
| Finalizar ocorrência com status `ATIVA`           | Altera status para `FINALIZADA` e persiste no banco                          |
| Finalizar ocorrência que **já está** `FINALIZADA` | Lança `BusinessException` e **não** executa o `save`                         |
| Finalizar ocorrência com ID **inexistente**       | Lança `ResourceNotFoundException`                                            |
| Listar ocorrências paginadas                      | Retorna `Page<OcorrenciaDTO>` com URL pública do Min.io montada corretamente |

Para executá-los via linha de comando, certifique-se de ter o **Maven** instalado e execute na raiz do projeto:

```bash
mvn clean test
```

---

## Escopo e Priorização de Entrega

Atendendo à instrução do edital sobre a forma de priorização: **100% dos requisitos gerais e específicos foram alcançados e implementados.** A priorização durante o desenvolvimento seguiu a seguinte ordem lógica para garantir a estabilidade do produto final:

1. **Infraestrutura Base:** Configuração inicial do Docker Compose (PostgreSQL e Min.io) e Flyway, garantindo um ambiente isolado e versionado desde o dia zero.
2. **Segurança:** Implementação da camada JWT antes dos endpoints de negócio, garantindo que o tempo de expiração de 30 minutos fosse validado de forma contínua.
3. **Regras de Negócio e Upload:** Construção dos CRUDs e integração do upload multipart com o Min.io.
4. **Filtros e Paginação:** Refinamento do endpoint de listagem com buscas dinâmicas (Specifications).
5. **Qualidade:** Criação dos testes unitários para a regra de finalização de ocorrência, assegurando a blindagem da lógica central contra regressões.
