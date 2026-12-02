Enzo Arantes e Gabriel Silvestre

# Rádio Recreio — trabalho final

API REST do tema 8, desenvolvida em Java 21, Spring Boot 4.0.10, JPA, Lombok e Bean Validation, com Microsoft SQL Server como banco principal. Branch de avaliação: `enzo-gabriel`.

## Como executar

### 1. Pré-requisitos

- JDK 21 (não apenas JRE 8) e `JAVA_HOME` apontando para ele.
- SQL Server acessível; SSMS, Azure Data Studio ou outro cliente SQL.
- O Maven Wrapper está incluído; não é necessário instalar Maven globalmente. A primeira execução precisa de internet.

### 2. Preparar o banco

Crie o banco `EscolaDB` em sua instância SQL Server, selecione-o e execute manualmente [schema.sql](schema.sql). O script cria a tabela e as restrições sem apagar dados; execute apenas uma vez em um banco ainda sem essa tabela.

A aplicação usa `spring.jpa.hibernate.ddl-auto=validate`: ela valida o mapeamento, mas não cria a tabela. A inicialização automática de scripts está desabilitada.

### 3. Configurar a conexão

Defina `DB_USER`, `DB_PASSWORD` e, se necessário, `DB_URL` no ambiente da IDE ou do terminal. Não coloque senhas no Git.

URL padrão: `jdbc:sqlserver://localhost:1433;databaseName=EscolaDB;encrypt=true;trustServerCertificate=false`.

Para SQL Server **local de desenvolvimento** com certificado autoassinado, configure explicitamente `DB_URL` com `trustServerCertificate=true`. Não use essa opção como padrão de produção.

Exemplo no PowerShell (substitua a senha local):

```powershell
$env:DB_USER = 'sa'
$env:DB_PASSWORD = '<sua-senha-local>'
$env:DB_URL = 'jdbc:sqlserver://localhost:1433;databaseName=EscolaDB;encrypt=true;trustServerCertificate=true'
.\mvnw.cmd spring-boot:run
```

No Linux/Git Bash, com as variáveis já configuradas:

```bash
./mvnw spring-boot:run
```

A API fica em `http://localhost:8080/api/musicas-recreio`. Não há interface gráfica: o enunciado pede backend e cliente HTTP.

## Ambiente local homologado neste computador

SQL Server 2025 Express instalado na instância `SQLEXPRESS`, banco `EscolaDB`, TCP somente em `127.0.0.1:1433`. A autenticação usa a conta Windows atual, sem senha SQL salva. O schema já foi executado: não tente criar novamente a tabela.

Para iniciar com as ferramentas portáteis preparadas neste computador, execute na raiz do projeto:

```powershell
& 'C:\Users\ENZO\.claude\radio-tools\jdk-download\jdk-21.0.13.1+2\bin\java.exe' '-Djava.library.path=C:\Users\ENZO\.claude\radio-tools\sql-auth' -jar '.\target\radio-recreio-0.0.1-SNAPSHOT.jar' '--spring.datasource.url=jdbc:sqlserver://127.0.0.1:1433;databaseName=EscolaDB;encrypt=true;trustServerCertificate=true;integratedSecurity=true' '--spring.datasource.username=' '--spring.datasource.password=' '--server.address=127.0.0.1'
```

Esse comando é específico deste computador. Em outra máquina, configure o JDK, SQL Server e a DLL de autenticação Windows correspondente à versão do driver (13.2.1 x64 neste build), ou use autenticação SQL pelas variáveis já descritas. Não inicie uma segunda cópia se a porta 8080 já estiver em uso.

Homologação concluída: 15 testes H2, 28 cenários HTTP no SQL Server e teste de 20 votos simultâneos (15 aceitos e 5 conflitos, sem perda de votos). Detalhes e limitações em [VERIFICACAO.md](VERIFICACAO.md).

## Rotas implementadas

| Método | Caminho após `/api/musicas-recreio` | Resultado |
|---|---|---|
| GET | vazio | 200, lista de músicas |
| GET | `/{id}` | 200, música; 404 se inexistente |
| POST | vazio | 201 e Location, cadastro |
| PUT | `/{id}` | 200, edição de título e/ou link antes da aprovação |
| DELETE | `/{id}` | 204 sem corpo |
| POST | `/{id}/votar` | 200, voto e eventual aprovação |

Cadastro:

```json
{
  "titulo": "Canção do intervalo",
  "artista": "Banda da escola",
  "linkPlataforma": "https://example.org/musica",
  "duracaoSegundos": 240
}
```

- Título, artista e link são obrigatórios; título/artista têm até 200 caracteres e link até 1000.
- A duração deve estar entre 1 e 300 segundos. O limite inferior é uma validação adicional de coerência.
- Todo cadastro começa com zero votos e `EM_VOTACAO`. Campos de ID, votos e status enviados pelo cliente são ignorados.
- A edição recebe título e/ou link; campos ausentes ou nulos são preservados. Valores em branco, tamanhos excedidos e edição sem campos alteráveis retornam 400. Outros atributos nunca são alterados por essa rota.
- O 15º voto muda o status para `APROVADA_TOCAR`. Novos votos e edições em música aprovada retornam 409.
- `REJEITADA` faz parte do domínio, mas o enunciado não define rota de rejeição. Não recebe votos; pode ser editada por ainda não estar aprovada.
- A votação e a edição usam transações e bloqueio pessimista por música. Não há identificação de votantes nem limite por pessoa, pois isso não foi solicitado.
- JSON/entrada inválida: 400; música inexistente: 404; conflito de estado: 409. As respostas de erro contêm `status`, `mensagem` e `campos`.

## Testar

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux/Git Bash:

```bash
./mvnw clean verify
```

Os testes de integração HTTP com MockMvc usam H2 **somente no perfil test**, sem exigir SQL Server ou senha. H2 é dependência de teste, não uma alternativa silenciosa ao banco principal. O perfil test usa `create-drop` e não executa o DDL Microsoft.

**Limitação:** testes H2 não validam o script SQL Server, certificados JDBC, collation ou os bloqueios na instância real. A homologação SQL Server exige executar o schema, iniciar a aplicação com `validate` e rodar a coleção contra ela.

Importe [a coleção Postman](postman/radio-recreio.postman_collection.json) e execute em ordem no Collection Runner. São 28 requisições, incluindo cadastro, edição, 15 votos, conflitos, dados inválidos e exclusão. A variável `baseUrl` começa em `http://localhost:8080`; o ID é capturado automaticamente. Cada execução cria e exclui sua própria música. A coleção inclui assertions, mas sua execução no Postman não é substituída pelos testes MockMvc.

## Correspondência com as aulas

- Aula 1: `schema.sql`, entidade, repositório, conexão e projeto Maven.
- Aula 2: controlador CRUD e coleção HTTP.
- Aula 3: voto transacional e aprovação automática.
- Aula 4: DTOs validados, tratamento de erros e testes de integração.

## Entrega no GitHub

Conta informada: `fl3xzin`. Branch: `enzo-gabriel`. Os nomes da dupla estão na primeira linha.

Fork criado: [fl3xzin/pw2-8-radio-recreio](https://github.com/fl3xzin/pw2-8-radio-recreio). A implementação está publicada na [branch enzo-gabriel](https://github.com/fl3xzin/pw2-8-radio-recreio/tree/enzo-gabriel), com commits por etapa. O remoto `origin` é o fork; `upstream` é o repositório da professora.

Não guardar tokens em URLs, arquivos ou commits. O Pull Request para o repositório da professora ainda não foi aberto: deve ser criado somente no último dia, conforme a orientação de entrega.

---

# Orientações originais da professora

# Guia de Projetos Práticos: Spring Boot API REST com Microsoft SQL Server (1 Entidade)

**Duração Total:** 8 Horas (4 encontros de 2 horas)  
**Nível:** Ensino Médio / Técnico  
**Foco:** Backend Completo em Java com Spring Boot e Microsoft SQL Server (DDL SQL, Entity, Repository, Controller, Validações e Regras de Negócio)

---

## 📅 Cronograma de Entregas por Aula (4 Semanas / 2h por Encontro)

O cronograma foi planejado para que compreendam todo o fluxo de engenharia de software no backend, iniciando pela **modelagem relacional em SQL Server** (escrita e execução de scripts DDL manuais) até a integração com Spring Data JPA, regras de negócio e testes via cliente HTTP.

```mermaid
gantt
    title Cronograma de Execução: Spring Boot + SQL Server (8 Horas Totais)
    dateFormat  DD/MM
    section Sprint Backend
    Script SQL Server, Conexão e JPA       :done, 04/11, 1d
    Controller REST e Operações Básicas    :active, 18/11, 1d
    Regras de Negócio e Validações:crit, 25/11, 1d
    Tratamento de Exceções & Testes Finais :crit, 02/12, 1d
```

### Aula 1 — 04/11: Script SQL Server, Conexão e Mapeamento JPA
* **Objetivo:** Criar a tabela no Microsoft SQL Server via script DDL, configurar o Spring Boot para conectar ao SQL Server e mapear a `@Entity` correspondente.
* **Entregáveis:**
  * **Script DDL SQL Server (`schema.sql`):** Criação da tabela com tipos nativos do SQL Server (`BIGINT IDENTITY(1,1)`, `VARCHAR`, `DATETIME2`, `BIT`, `DECIMAL`), chaves primárias e restrições `NOT NULL`.
  * Criação do projeto Spring Boot com as dependências: `Spring Web`, `Spring Data JPA`, `MS SQL Server Driver` (`com.microsoft.sqlserver:mssql-jdbc`), `Lombok` e `Validation`.
  * Configuração do `application.properties` com URL de conexão JDBC do SQL Server (`jdbc:sqlserver://...`), usuário, senha e `spring.jpa.hibernate.ddl-auto=validate` (garantindo que o script criado seja respeitado).
  * Classe `@Entity` mapeada com `@Table`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` e anotações `@Column`.
  * Interface `Repository` estendendo `JpaRepository<Entidade, Long>`.
  * Aplicação iniciando com conexão estabelecida e validada com o SQL Server.

### Aula 2 — 18/11: Camada Web e Operações CRUD Básicas
* **Objetivo:** Implementar o `@RestController` e expor as operações fundamentais de leitura, inserção e remoção integradas ao SQL Server.
* **Entregáveis:**
  * Classe `@RestController` com anotação `@RequestMapping("/api/...")`.
  * Endpoint `GET` para listagem completa retornando `ResponseEntity<List<Entidade>>`.
  * Endpoint `GET /{id}` para busca individual com verificação de existência (`Optional` ou `orElseThrow`).
  * Endpoint `POST` para criação inicial do registro (`HttpStatus.CREATED`) persistindo no SQL Server.
  * Endpoint `DELETE /{id}` com retorno `HttpStatus.NO_CONTENT`.
  * Coleção de requisições criada e validada no Postman, Insomnia ou Bruno.

### Aula 3 — 25/11: Regras de Negócio
* **Objetivo:** Implementação da regra central do tema.
* **Entregáveis:**
  * Implementação da **Regra de Negócio** (cálculos automáticos, validações lógicas e transições de status).
  * Endpoint específico exposto no Controller (`PATCH` ou `POST` de ação) invocando a regra de negócio.

### Aula 4 — 02/12: Validações, Tratamento de Erros e Homologação
* **Objetivo:** Implementar validações e finalizar os testes integrados.
* **Entregáveis:**
  * Validações de entrada na requisição (`NotNull`, `NotBlank`, `Min`, `Max`, etc).
  * Retorno de status `400 Bad Request` ou `409 Conflict`.
  * Bateria de testes com cenários de sucesso (status 200/201) e cenários de falha da regra de negócio (status 400/404/409).

---

### 1. Configuração do `application.properties`
```properties
# Conexão com Microsoft SQL Server
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=EscolaDB;encrypt=true;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=SuaSenhaForte123!
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

# Hibernate / JPA
# "validate" valida se o script DDL executado no SQL Server confere exatamente com as anotações Java
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.SQLServerDialect
```

---

## 🏛️ Arquitetura de Camadas Esperada no Projeto

```mermaid
graph TD
    subgraph cliente["Testes de API (Postman / Bruno / Insomnia)"]
        REQ["JSON Request / Endpoints HTTP"]
    end

    subgraph spring["Arquitetura em Camadas (Java)"]
        C["@RestController (Rotas, Regras de Negócio e Códigos HTTP)"]
        R["@Repository (Spring Data JPA)"]
        E["@Entity (Mapeamento Objeto-Relacional)"]
    end

    subgraph banco["Banco de Dados Relacional"]
        SCRIPT["📜 Script DDL (CREATE TABLE)"] -.-> MSSQL[("Microsoft SQL Server")]
        R <-->|"Conexão JDBC (Porta 1433)"| MSSQL
    end

    REQ <-->|HTTP 200, 201, 400, 404| C
    C --> R
    R -.-> E
```

---

## 🚀 O Projeto Prático com Script SQL Server e Regras de Negócio

---

### 8. Playlist e Votação da Rádio do Recreio
* **Contexto:** Os alunos sugerem faixas musicais para tocar no intervalo, com votação pública e aprovação direta ao atingir a meta.
* **Entidade:** `MusicaRecreio`
  * Atributos: `id` (Long), `titulo` (String), `artista` (String), `linkPlataforma` (String), `duracaoSegundos` (Integer), `totalVotos` (Integer), `status` (String: `EM_VOTACAO`, `APROVADA_TOCAR`, `REJEITADA`)
* **Endpoints:**
  * `GET /api/musicas-recreio` — Lista músicas sugeridas para o recreio.
  * `GET /api/musicas-recreio/{id}` — Detalhes da música sugerida.
  * `POST /api/musicas-recreio` — **Regra de Negócio no Cadastro:** Valida se a música tem até 300 segundos (5 minutos) e inicia com `totalVotos = 0` e `status = "EM_VOTACAO"`.
  * `PUT /api/musicas-recreio/{id}` — Edita link ou título antes da aprovação.
  * `DELETE /api/musicas-recreio/{id}` — Remove faixa inadequada.
  * `POST /api/musicas-recreio/{id}/votar` — **Regra de Negócio:** Incrementa voto e aprova automaticamente se atingir 15 votos.
* **Pseudocódigo da Regra de Negócio:**
```text
FUNCAO cadastrarMusica(dados):
    SE dados.duracaoSegundos > 300 ENTAO:
        LANCAR_ERRO("A música não pode exceder o limite de 5 minutos (300 segundos).")
    FIM_SE

    dados.totalVotos = 0
    dados.status = "EM_VOTACAO"

    RETORNAR salvar(dados)
FIM_FUNCAO

FUNCAO votarMusica(id):
    musica = buscarPorId(id)

    SE musica.status != "EM_VOTACAO" ENTAO:
        LANCAR_ERRO("Apenas faixas em votação ativa podem receber votos.")
    FIM_SE

    musica.totalVotos = musica.totalVotos + 1

    SE musica.totalVotos >= 15 ENTAO:
        musica.status = "APROVADA_TOCAR"
    FIM_SE

    RETORNAR salvar(musica)
FIM_FUNCAO
```

---
