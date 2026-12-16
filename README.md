# API de Domínios

Serviço de consulta, somente leitura, que fornece a outras APIs os domínios de **cores** e de **UF** (unidades
federativas), com identificadores fixos.

- Java 25, Spring Boot 4.2.0 e Maven (pelo Maven Wrapper, sem instalar o Maven).
- Sem banco de dados: os dados ficam em memória.
- Sem autenticação.

## Requisitos

- **JDK 25.**
- **Node.js 18 ou mais novo**, só para rodar a verificação das especificações (`onp-spec`). A aplicação não usa Node.

## Rodar no IntelliJ IDEA

1. **File > Open** e escolha a pasta do projeto. O IntelliJ reconhece o `pom.xml` e importa o projeto Maven.
2. Em **File > Project Structure > Project**, selecione um SDK **25**.
3. No seletor de execução, escolha **API de Domínios** (configuração versionada em `.run/`) e clique em **Run**.

A aplicação sobe em `http://localhost:8080`.

## Rodar pelo terminal

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`. Para usar outra porta:
`./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=9090`.

## Endpoints

| Método | Caminho | Resposta |
|---|---|---|
| `GET` | `/api/v1/cores` | 11 cores, em ordem alfabética de nome |
| `GET` | `/api/v1/uf` | 27 UFs, em ordem alfabética de sigla |

As respostas são arrays JSON. Os `id`s são UUIDs fixos: não mudam entre reinícios nem entre versões, e a API
consumidora pode guardá-los. Outros métodos nesses caminhos recebem `405`.

### Cores

```bash
curl http://localhost:8080/api/v1/cores
```

```json
[
  {"id": "4ce18b6a-50fb-42c7-ae7d-b7d0546c437f", "nome": "Amarelo"},
  {"id": "8a135602-4d8d-4292-a26a-3ec4e125fe81", "nome": "Azul"},
  {"id": "e86af5fe-791a-4361-ae47-04131982c4e3", "nome": "Branco"}
]
```

(trecho; a lista completa tem 11 cores, de Amarelo a Vermelho)

### UF

```bash
curl http://localhost:8080/api/v1/uf
```

```json
[
  {"id": "a4bcc6ea-f477-469e-9151-1571f2df8b38", "codigoIbge": 12, "sigla": "AC", "nome": "Acre"},
  {"id": "ea4b4a37-84cc-4691-8fdf-7a32d008dbe7", "codigoIbge": 27, "sigla": "AL", "nome": "Alagoas"},
  {"id": "1bac5c19-118d-4894-b16c-0f76ac804522", "codigoIbge": 13, "sigla": "AM", "nome": "Amazonas"}
]
```

(trecho; a lista completa tem as 27 UFs, de AC a TO, com os dados da API de localidades do IBGE)

As tabelas completas, com todos os ids, estão no
[documento de design](.spec/features/api-dominios/design.md#5-solução-e-arquitetura).

## Testes e qualidade

```bash
./mvnw verify
```

O `verify` roda os testes e os gates de qualidade. O build falha se algum deles não passar:

- **Cobertura (JaCoCo):** mínimo de 50% de instruções e de branches em cada classe. Relatório em
  `target/site/jacoco/index.html`.
- **Checkstyle:** regras em `src/main/resources/checkstyle/`.
- **PMD:** regras em `src/main/resources/pmd/ruleset.xml`. Relatório em `target/pmd.xml`.

Durante o desenvolvimento, `./mvnw verify -Din-development=true` pula testes, cobertura, Checkstyle e PMD.

## Especificações (onp-spec)

O projeto segue o desenvolvimento orientado a especificações do onp-spec. As especificações ficam em `.spec/`, e cada
critério de aceite (`AC-xxx`) tem um teste com a tag `@spec:AC-xxx` no `@DisplayName`.

```bash
node .claude/skills/onp-spec-driven/scripts/onp-spec.mjs verify api-dominios
node .claude/skills/onp-spec-driven/scripts/onp-spec.mjs audit --ci
```

O `verify` roda `scripts/surefire-tap.mjs`, que executa `./mvnw clean verify` e converte os relatórios do Surefire em
TAP. Se o build falhar em qualquer gate, nenhum critério fica provado.
