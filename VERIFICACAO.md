# Estado da verificação

## Conferido nesta preparação

- Repositório oficial clonado localmente.
- Branch atual: `enzo-gabriel`.
- Primeira linha do README: `Enzo Arantes e Gabriel Silvestre`.
- `git diff --check` sem erros.
- JSON da coleção Postman lido com sucesso: 28 requisições.
- JDK 21 portátil baixado de Adoptium e checksum SHA-256 conferido; não instalado globalmente.
- Spring Boot 4.0.10 confirmado nos metadados do Maven Central.

## Compilação e testes aprovados

Após autorização para executar o Maven Wrapper, `./mvnw clean verify` terminou com código de saída 0, usando o JDK 21 portátil.

- **15 testes executados, 0 falhas, 0 erros e 0 ignorados.**
- Testes de integração Spring Boot/MockMvc com H2 no perfil `test`.
- Cobertura: CRUD, duração limite e inválida, entradas ausentes/JSON inválido, proteção de campos internos, edição parcial, votação até o 15º voto, conflitos após aprovação, estado rejeitado e recursos inexistentes.
- Pacote executável gerado: `target/radio-recreio-0.0.1-SNAPSHOT.jar`.
- Relatório: `target/surefire-reports/br.com.radiorecreio.MusicaRecreioIntegrationTest.txt` (gerado pelo build, não versionado).
- A falha anterior de resolução de `4.0.10.RELEASE` foi resolvida com a versão publicada `4.0.10`. A execução posterior passou sem novas alterações no código.

## SQL Server local instalado

- SQL Server 2025 Express 17.0.1000.7 instalado; relatório final do instalador: Aprovado, código 0.
- Serviço `MSSQL$SQLEXPRESS` confirmado em execução.
- Conexão local com autenticação Windows comprovada por consulta a `@@VERSION`.
- Inspeção inicial encontrou somente bancos de sistema. Em seguida foi criado `EscolaDB` e executado `schema.sql` com sucesso.
- Após autorização, TCP foi habilitado somente em `127.0.0.1:1433`. A escuta foi confirmada com `Get-NetTCPConnection`. Named Pipes continua desabilitado; nenhuma regra de firewall foi criada.

## Homologação SQL Server aprovada

- API iniciada pelo preview, conectando a `EscolaDB` com autenticação Windows e a DLL oficial Microsoft JDBC Auth 13.2.1 x64 (assinatura digital válida).
- Perfil principal, sem H2: Hibernate validou o esquema com `ddl-auto=validate` e inicializou com sucesso.
- **28 cenários HTTP aprovados**, equivalentes ao fluxo da coleção: cadastro, lista, busca, duas edições, entradas inválidas, inexistente, 15 votos, conflitos após aprovação, exclusão e busca após exclusão.
- **20 requisições de voto simultâneas:** 15 respostas 200, 5 respostas 409; registro final com exatamente 15 votos e status `APROVADA_TOCAR`.
- Registros criados pelos testes excluídos; GET final retornou 200 com lista vazia.
- Consulta aos logs do servidor não encontrou erros. Há um aviso não bloqueante de que o dialeto SQL Server pode ser detectado automaticamente.
- API HTTP também restrita a `127.0.0.1:8080`.

## Coleção Postman executada com Newman

- Coleção executada com Newman, executor de coleções Postman, contra a API conectada ao SQL Server.
- **28 requisições e 44 assertions aprovadas, 0 falhas.**
- Relatório JSON completo em `target/newman-report.json` (artefato local, não versionado).

## Limitações

- Não foi utilizado o aplicativo gráfico Postman; a coleção foi executada pelo Newman, além da verificação HTTP no preview.
- A homologação é de desenvolvimento local, não uma certificação para produção. Usa confiança explícita no certificado autoassinado local e autenticação da conta Windows atual.

## GitHub e entrega

- Autenticação segura GitHub concluída pelo navegador, com conta `fl3xzin` confirmada.
- Fork criado e vínculo com o repositório oficial verificado: https://github.com/fl3xzin/pw2-8-radio-recreio.
- `origin` aponta para o fork de `fl3xzin`; `upstream` aponta para `Eliane-Marion/pw2-8-radio-recreio`.
- Autoria local configurada como Enzo Arantes, usando o endereço privado GitHub `105756368+fl3xzin@users.noreply.github.com`, derivado do ID público confirmado da conta.
- Commits locais por etapa: `99af4b7` (projeto e persistência), `58a801f` (CRUD e votação), `45a4746` (testes e coleção); documentação registrada em commit próprio.
- Branch `enzo-gabriel` publicada no fork por `git push -u origin enzo-gabriel`.
- Pull Request de entrega ainda não aberto, conforme a orientação de fazê-lo somente no último dia.
- O token exposto na conversa não foi usado ou salvo no projeto; deve ser revogado pelo titular.

## Próxima verificação necessária

A compilação, os 15 testes H2, a homologação HTTP no SQL Server e a coleção Postman via Newman já passaram. O banco e a tabela já existem; não executar novamente CREATE TABLE. Login seguro, fork e publicação da branch concluídos. Abrir o PR apenas no dia de entrega indicado pela professora.
