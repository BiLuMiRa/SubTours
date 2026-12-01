# SubTours — API REST

API REST desenvolvida para o projeto da disciplina de **Programação para Web 3**. O sistema organiza informações sobre cavernas e expedições científicas, incluindo dados relacionados a setores de pesquisa, autorizações, planos de segurança, relatórios, coletas, amostras e equipamentos.

O escopo REST implementado neste projeto oferece CRUD de cavernas e expedições, filtros e paginação de expedições, envio e download de documentos associados a expedições, autenticação JWT e documentação OpenAPI/Swagger.

[Diagrama de classes UML](https://lucid.app/lucidchart/a4eca017-bd3f-41ba-840d-09cd4d54c86d/edit?viewport_loc=-803%2C-350%2C3738%2C1969%2C0_0&invitationId=inv_f64f6de1-c8e5-4619-94f6-0b2fb15829d4)

## Tecnologias

- Java 17
- Spring Boot 3.4.3, Spring MVC e Spring Data JPA
- PostgreSQL
- Spring Security e JWT (Bearer)
- Springdoc OpenAPI / Swagger UI
- Maven Wrapper

## Requisitos

- JDK 17 ou superior instalado e configurado no `PATH`.
- PostgreSQL instalado e em execução.
- Um banco chamado `subtours` e um usuário com permissão para acessá-lo.

## Preparar o banco de dados

Crie o banco `subtours` no PostgreSQL. Você pode fazer isso pelo pgAdmin ou, se o cliente `psql` estiver instalado e no `PATH`, pelo PowerShell:

```powershell
psql -h localhost -p 5432 -U postgres -c "CREATE DATABASE subtours;"
```

Na pasta do projeto, configure as variáveis de ambiente no mesmo terminal em que vai iniciar a API. Troque o texto de exemplo pela senha do seu PostgreSQL:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/subtours"
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "sua_senha_do_postgres"
```

O projeto usa `spring.jpa.hibernate.ddl-auto=update`; ao iniciar, o Hibernate cria ou atualiza as tabelas a partir das entidades. Isso não insere os dados demonstrativos do arquivo SQL. 

## Iniciar a API

Com as variáveis do banco configuradas, execute na pasta `SubTours`:

```powershell
.\mvnw.cmd spring-boot:run
```

A API usa a porta padrão **8080**. Para encerrá-la, pressione `Ctrl + C` no terminal em que está rodando. Se a porta já estiver ocupada, encerre a instância antiga da API antes de iniciar outra.

As variáveis configuradas no PowerShell valem para aquele terminal. Se abrir outro terminal, configure-as novamente.

## Swagger e OpenAPI

Com a API em execução:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Especificação OpenAPI em JSON: <http://localhost:8080/v3/api-docs>

No Swagger, use **Authorize** e informe o token JWT obtido no login. O Swagger e o documento OpenAPI não exigem autenticação.

## Autenticação e autorização

Faça login em `POST /api/auth/login` com JSON:

```json
{
  "login": "admin",
  "senha": "Admin@123"
}
```

Na base demonstrativa vazia, são criados estes usuários:

| Login | Senha demonstrativa | Perfil |
|---|---|---|
| `admin` | `Admin@123` | `ADMINISTRADOR` |
| `pesquisador` | `Pesq@123` | `PESQUISADOR` |
| `consulta` | `Cons@123` | `CONSULTA` |

Essas credenciais são apenas para desenvolvimento local. A API só cria essas contas quando ainda não há nenhum usuário cadastrado; se a tabela já tiver usuários, elas não serão recriadas automaticamente.

A resposta do login contém `accessToken`. Envie-o nas rotas protegidas no cabeçalho:

```text
Authorization: Bearer <accessToken>
```

| Operação | ADMINISTRADOR | PESQUISADOR | CONSULTA |
|---|:---:|:---:|:---:|
| Listar e consultar cavernas e expedições | Sim | Sim | Sim |
| Cadastrar, atualizar e remover cavernas e expedições | Sim | Sim | Não |
| Enviar documentos de expedições | Sim | Sim | Não |
| Baixar documentos de expedições | Sim | Sim | Sim |

O login é público. As demais rotas da API exigem autenticação, exceto a documentação Swagger/OpenAPI.

### Exemplo de login no PowerShell

```powershell
$body = @{ login = "admin"; senha = "Admin@123" } | ConvertTo-Json
$resposta = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

$token = $resposta.accessToken
$headers = @{ Authorization = "Bearer $token" }
Invoke-RestMethod -Uri "http://localhost:8080/api/cavernas?page=0&size=5" -Headers $headers
```

## Endpoints disponíveis

Todas as rotas abaixo, exceto o login, exigem Bearer token. As permissões por perfil estão na tabela de autorização acima.

### Autenticação

| Método | Rota | Acesso |
|---|---|---|
| `POST` | `/api/auth/login` | Público; recebe login e senha e retorna JWT |

### Cavernas

A rota usa o recurso no plural: `/api/cavernas`.

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/cavernas` | Lista cavernas com paginação |
| `GET` | `/api/cavernas/{id}` | Busca uma caverna pelo ID |
| `POST` | `/api/cavernas` | Cadastra uma caverna |
| `PUT` | `/api/cavernas/{id}` | Atualiza uma caverna |
| `DELETE` | `/api/cavernas/{id}` | Remove uma caverna |

### Expedições

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/expedicoes` | Lista expedições com paginação |
| `GET` | `/api/expedicoes/{id}` | Busca uma expedição pelo ID |
| `GET` | `/api/expedicoes/filtros` | Filtra expedições pelos parâmetros informados |
| `POST` | `/api/expedicoes` | Cadastra uma expedição |
| `PUT` | `/api/expedicoes/{id}` | Atualiza uma expedição |
| `DELETE` | `/api/expedicoes/{id}` | Remove uma expedição |
| `PUT` | `/api/expedicoes/{id}/autorizacao/pdf` | Envia o PDF da autorização ambiental |
| `GET` | `/api/expedicoes/{id}/autorizacao/pdf` | Baixa o PDF da autorização ambiental |
| `PUT` | `/api/expedicoes/{id}/plano-seguranca/mapa` | Envia o mapa do plano de segurança |
| `GET` | `/api/expedicoes/{id}/plano-seguranca/mapa` | Baixa o mapa do plano de segurança |
| `PUT` | `/api/expedicoes/{id}/relatorio/arquivo` | Envia o arquivo do relatório |
| `GET` | `/api/expedicoes/{id}/relatorio/arquivo` | Baixa o arquivo do relatório |

Os endpoints `PUT` de arquivos recebem `multipart/form-data`, no campo `arquivo`. Os endpoints `GET` devolvem o documento para download.

### Paginação e ordenação

As listagens paginadas aceitam os parâmetros do Spring Data:

- `page`: índice da página, começando em zero.
- `size`: quantidade de registros por página.
- `sort`: campo e direção da ordenação.

Exemplos:

```text
GET /api/cavernas?page=0&size=5&sort=nomeCaverna,asc
GET /api/expedicoes?page=0&size=5&sort=inicio,desc
```

Os tamanhos padrão são 10 registros por página; a ordenação padrão é por `nomeCaverna` para cavernas e `inicio` para expedições.

### Filtros de expedições

`GET /api/expedicoes/filtros` aceita filtros opcionais:

| Parâmetro | Uso |
|---|---|
| `situacao` | Situação: `PLANEJADA`, `AUTORIZADA`, `EM_ANDAMENTO`, `CONCLUIDA` ou `CANCELADA` |
| `dataInicio` | Data/hora inicial em ISO 8601, por exemplo `2026-12-01T08:00:00` |
| `dataFim` | Data/hora final em ISO 8601 |
| `idCaverna` | ID da caverna vinculada |
| `orcamentoMinimo` | Orçamento mínimo |

Exemplo:

```text
GET /api/expedicoes/filtros?situacao=PLANEJADA&idCaverna=1&orcamentoMinimo=500
```

## Respostas de erro

Os erros são tratados pelo `GlobalExceptionHandler` e usam o DTO `ErrorResponse`. Em geral, o corpo inclui instante, status HTTP, nome do erro, mensagem e caminho da requisição. Erros de validação também podem incluir detalhes dos campos.

Status comuns:

- `400 Bad Request`: corpo inválido, validação ou parâmetro em formato incorreto.
- `401 Unauthorized`: token ausente, inválido ou credenciais incorretas.
- `403 Forbidden`: usuário autenticado sem o perfil necessário.
- `404 Not Found`: recurso ou documento não encontrado.
- `409 Conflict`: conflito com uma restrição de integridade ou regra do recurso.

## Organização do projeto

- `api`: controllers REST e rotas.
- `dto`: objetos de entrada e saída da API.
- `model`: entidades persistidas no PostgreSQL.
- `repository`: repositórios Spring Data JPA e consultas.
- `service`: regras de negócio.
- `mapper`: conversão entre entidades e DTOs.
- `security`: configuração do Spring Security, JWT e respostas de autenticação.
- `exception`: tratamento global de erros.
- `config`: configuração do OpenAPI e rotinas executadas na inicialização.
- `bd/inserts-subtours_api.sql`: dados demonstrativos para o banco.

Na inicialização, `CargaInicial` executa consultas demonstrativas de expedições e imprime seus resultados no terminal; ela não substitui a carga do arquivo SQL.
