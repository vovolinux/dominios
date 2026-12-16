<!-- onp-spec:documentation-contract=v1 -->

# TDD: api dominios

> feature: api-dominios
> status: revisado

[PRD](prd.md) · [ADR](adr.md) · [Spec](spec.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)

## 1. Identificação e responsáveis

- Autor: Claude Code (sessão de 2026-12-16), a pedido do dono do repositório `vovolinux/dominios`.
- Responsável técnico e aprovador: dono do repositório.
- Versão 1, revisada após a confirmação das suposições da [spec](spec.md#suposições) em 2026-12-16.

## 2. Contexto e sistema atual

O repositório só tem a estrutura do onp-spec (`.spec/`, `onpspec.config.json` e a skill em `.claude/`). Não há código,
build nem domínios anteriores. Esta feature define a stack do projeto.

## 3. Problema e motivação

Outra API precisa das listas de cores e de UFs ([PRD](prd.md#problema-público-e-contexto)). Sem um serviço comum,
cada consumidor mantém sua cópia, e as listas e ids divergem.

## 4. Escopo e não objetivos

- **Entregas:** `GET /api/v1/cores` (AC-001 a AC-003) e `GET /api/v1/uf` (AC-004 a AC-006), build Maven com gate de cobertura e
  integração com o `onp-spec verify`.
- **Não objetivos:** cadastro e edição, consulta por item, filtros, paginação, autenticação, banco, implantação,
  Docker, CI e CORS ([spec](spec.md#fora-de-escopo)).

## 5. Solução e arquitetura

### Componentes

Projeto Maven `br.com.vovolinux:dominios:0.0.1`, nome "API de Domínios". Pacote base `br.com.vovolinux.dominios`,
organizado por domínio:

| Componente | Responsabilidade |
|---|---|
| `DominiosApplication` | Classe de inicialização do Spring Boot |
| `cor.Cor` | `record Cor(UUID id, String nome)` |
| `cor.CatalogoCores` | `@Component` com a lista imutável de cores, já ordenada |
| `cor.CorController` | `@RestController` com `GET /api/v1/cores` |
| `uf.Uf` | `record Uf(UUID id, int codigoIbge, String sigla, String nome)` |
| `uf.CatalogoUfs` | `@Component` com a lista imutável de UFs, já ordenada |
| `uf.UfController` | `@RestController` com `GET /api/v1/uf` |

Fluxo: requisição HTTP → controller → catálogo (lista em memória) → JSON serializado pelo Jackson. O controller
depende do catálogo por injeção no construtor. Os catálogos não têm estado mutável: devolvem `List.copyOf`.

### Contrato HTTP

| Método e caminho | Sucesso | Corpo |
|---|---|---|
| `GET /api/v1/cores` | 200, `application/json` | Array de `{"id": "<uuid>", "nome": "<texto>"}`, em ordem alfabética de `nome` |
| `GET /api/v1/uf` | 200, `application/json` | Array de `{"id": "<uuid>", "codigoIbge": <inteiro>, "sigla": "<UF>", "nome": "<texto>"}`, em ordem alfabética de `sigla` |

Outros métodos nesses caminhos recebem 405 e caminhos inexistentes recebem 404, com a resposta padrão do Spring Boot.
O prefixo `/api/v1` é comum aos dois endpoints (ASM-006). Nomes de cores e siglas de UF não têm acentos, então a
ordenação por comparação simples de texto basta.

### Dados de cores (proposta, ASM-005)

| id | nome |
|---|---|
| 4ce18b6a-50fb-42c7-ae7d-b7d0546c437f | Amarelo |
| 8a135602-4d8d-4292-a26a-3ec4e125fe81 | Azul |
| e86af5fe-791a-4361-ae47-04131982c4e3 | Branco |
| 6a98a121-102a-4b36-8606-323502d706b9 | Cinza |
| 4f54e713-2093-41c0-8516-7f36adfdd323 | Laranja |
| dc32a688-22cf-403a-97f6-e7a197218b16 | Marrom |
| 30478649-eb8f-4a76-ab8e-d52516c12d4d | Preto |
| 22be5b9d-1f04-409d-8616-6e1ed5192ff6 | Rosa |
| c7e28ef5-3f2d-4246-bbc8-dbbabd15ad6c | Roxo |
| 4fca9535-ae7b-460e-a3c7-7f68a396dfed | Verde |
| 863ff446-f249-4606-ba75-b45088ebcba9 | Vermelho |

### Dados de UF (IBGE, consultado em 2026-12-16)

| id | codigoIbge | sigla | nome |
|---|---|---|---|
| 39529d0d-fd75-40f7-b898-a22328e00010 | 11 | RO | Rondônia |
| a4bcc6ea-f477-469e-9151-1571f2df8b38 | 12 | AC | Acre |
| 1bac5c19-118d-4894-b16c-0f76ac804522 | 13 | AM | Amazonas |
| 36615e9a-1d64-4040-b9b2-836b98c1c652 | 14 | RR | Roraima |
| 45471fd0-8d75-40b2-8e7d-f47ff86268f7 | 15 | PA | Pará |
| cec3cfdf-b082-41d6-adfa-674da4baae8c | 16 | AP | Amapá |
| 77f399c5-4103-4c4f-b832-3578e48841cb | 17 | TO | Tocantins |
| 1e27e9da-df37-4373-97e7-fb939397c877 | 21 | MA | Maranhão |
| 825d320a-b712-485d-a636-d4f118a0aa6a | 22 | PI | Piauí |
| 8ba78fe8-1dfb-4d7f-8d85-64376cc3643e | 23 | CE | Ceará |
| d90c5340-b72f-4f76-9fde-a846b616d781 | 24 | RN | Rio Grande do Norte |
| 14e339fa-ca89-4068-beb0-5595ed93fe36 | 25 | PB | Paraíba |
| 1429df4f-532b-42d0-b87a-445bd3b731a2 | 26 | PE | Pernambuco |
| ea4b4a37-84cc-4691-8fdf-7a32d008dbe7 | 27 | AL | Alagoas |
| ceef13a0-bb6a-4f9a-835d-2b8280208d37 | 28 | SE | Sergipe |
| 642ff769-7d47-4903-96c7-bd686a79f75f | 29 | BA | Bahia |
| 745281fc-10be-4d4d-8cfd-c571fe15f126 | 31 | MG | Minas Gerais |
| 9604102a-9753-43aa-83f0-e7cd9a2b0acc | 32 | ES | Espírito Santo |
| b6a2308b-f332-4bd8-8e6f-84734f428b8b | 33 | RJ | Rio de Janeiro |
| ab1e732f-62ea-4d14-ab1d-28b8129d64ce | 35 | SP | São Paulo |
| 7d9e026b-bb76-4c9d-95ae-440c7e6748a6 | 41 | PR | Paraná |
| d3ec6e12-5039-475d-b0cf-bb3834c90de2 | 42 | SC | Santa Catarina |
| 608383b3-811d-4714-a79d-998d0b50571b | 43 | RS | Rio Grande do Sul |
| 646e1ed2-dcfe-4d66-873f-790bfb8b4ff0 | 50 | MS | Mato Grosso do Sul |
| b5ce5256-870d-4cb0-844b-3319f2ae2222 | 51 | MT | Mato Grosso |
| 834d415e-10c2-4b6e-8eb8-108e82a6a419 | 52 | GO | Goiás |
| 767b0dc1-89fb-4195-9403-d293807932ae | 53 | DF | Distrito Federal |

A tabela está em ordem de código IBGE só para conferência; a resposta sai em ordem de sigla (ASM-002). Os ids são
UUID v4 gerados uma única vez em 2026-12-16. Depois de publicados, não mudam (ASM-001).

### Práticas de implementação (Java 25)

Do `modelo-servico-java` vêm só as regras de build (JaCoCo, Checkstyle e PMD); os padrões de código Java dele não são
usados. O código segue boas práticas atuais e usa recursos recentes da linguagem quando eles trazem ganho real:

| Recurso | Onde | Ganho |
|---|---|---|
| Records com construtor compacto (Java 16) | `Cor`, `Uf` | Imutabilidade; validação de invariantes (UUID não nulo, nome não vazio, sigla `^[A-Z]{2}$`, código IBGE de 11 a 53) |
| Corpos de construtor flexíveis (JEP 513, final no Java 25) | Construtor secundário dos records, que recebe o id como texto | Converte e valida o texto antes de chamar `this(...)` |
| Declaração de import de módulo (JEP 511, final no Java 25) | `import module java.base;` onde várias classes do JDK são usadas | Menos imports sem esconder dependências de terceiros |
| Comentários de documentação em Markdown (JEP 467, Java 23) | Documentação de tipos e métodos públicos (`///`) | Javadoc legível no código-fonte |
| Stream Gatherers (JEP 485, Java 24) | Testes de ordenação (`Gatherers.windowSliding(2)`) | Confere cada par vizinho sem índices manuais |
| Variáveis sem nome `_` (JEP 456, Java 22) | Lambdas e padrões em que o valor é ignorado | Deixa explícito o que não é usado |
| `SequencedCollection` (Java 21) | `getFirst()` e `getLast()` nos testes | Primeiro e último item sem índice |
| Threads virtuais (Java 21) | `spring.threads.virtual.enabled=true` | Requisições atendidas por threads virtuais |
| `Stream.toList()` | Catálogos | Lista imutável, ordenada uma vez na construção |

Demais práticas: injeção por construtor, classes `final` quando não há extensão, controllers sem estado, nenhum
`null` devolvido e testes com `MockMvcTester` (API fluente do Spring com AssertJ).

### Falhas

Não há dependência externa em tempo de execução: os únicos erros possíveis são os do próprio servidor HTTP (404, 405
e 500 inesperado), com o tratamento padrão do Spring Boot.

## 6. Riscos e mitigação

| Risco | Evidência / hipótese | Probabilidade | Impacto | Mitigação | Responsável |
|---|---|---|---|---|---|
| A API cliente gravar um id que depois muda | Hipótese: ids servem de chave estrangeira no consumidor | Baixa | Alto | Ids fixos no código, testados por AC-003 e AC-006 | Dono do repositório |
| Lista de cores não atender ao uso real | Lista proposta sem norma ([research](research.md)) | Média | Médio | Aprovação explícita (ASM-005) antes da implementação | Dono do repositório |
| Dados de UF desatualizados | IBGE altera UFs raramente | Muito baixa | Médio | Fonte e data registradas; revisão por nova feature | Dono do repositório |
| `verify` não reconhecer os testes Java | O onp-spec não lê JUnit XML nativamente | Média | Alto | Conversor Surefire → TAP testado em T-001 | Equipe |
| Spring Boot 4.2.0 incompatível com algum plugin | Versão final recente | Baixa | Médio | Build completo no T-001 antes dos domínios | Equipe |
| Regras do Checkstyle do modelo usarem módulos removidos no Checkstyle 14 | Modelo usava versão antiga | Média | Baixo | Ajustar só o nome do módulo, sem afrouxar a regra; registrar no T-001 | Equipe |

## 7. Plano de implementação

1. **T-001** cria o projeto (pom, wrapper, aplicação, Checkstyle, PMD, conversor TAP, config do onp-spec). Bloqueia
   as demais.
2. **T-002** (cores) e depois **T-003** (UF), em sequência nesta sessão por escolha do cliente (os arquivos são
   disjuntos, então o paralelismo seria possível).
3. **T-004** documenta o uso: `README.md` em PT-BR (requisitos, IntelliJ IDEA, `mvnw`, endpoints com exemplos e
   testes) e `.run/DominiosApplication.run.xml` (configuração de execução versionada do IntelliJ).
4. Branch `feat/api-dominios` a partir da `dev`, um commit por tarefa. Com `verify` e `audit --ci` limpos, push da
   branch e PR para a `dev`, sem merge (autorizado pelo cliente em 2026-12-16).
3. Ao final: `onp-spec verify api-dominios` e `onp-spec audit --ci`.

## 8. Segurança e privacidade

- Sem autenticação, por decisão do cliente: os dados são públicos (lista de cores e dados abertos do IBGE).
- Sem dados pessoais, sem retenção, sem segredos (P-002 atendido trivialmente).
- Abuso (excesso de chamadas) fica a cargo da rede ou infraestrutura, fora do escopo.
- Somente leitura: não há entrada do usuário além do caminho HTTP, então não há superfície de injeção.

## 9. Estratégia de testes

- Testes de integração com `@SpringBootTest` e `MockMvc`, um por critério, com `@DisplayName` contendo
  `@spec:AC-xxx`.
- AC-001 e AC-004 conferem a lista completa contra as tabelas da seção 5; AC-002 e AC-005 conferem a ordem;
  AC-003 e AC-006 conferem ids fixos de itens específicos.
- **Cobertura (ASM-004):** mesmas regras do `modelo-servico-java`, com mínimo de 0.50. JaCoCo
  0.8.16 (a referência usa 0.8.14; a 0.8.16 é a mais nova e suporta Java 25), propriedade `code.coverage.ratio`
  = `0.50`, regra por `CLASS` com `INSTRUCTION` e `BRANCH` `COVEREDRATIO` ≥ `${code.coverage.ratio}`, exclusão de
  `**/gen/**`, `skip` por `${in-development}` (padrão `false`), execuções `prepare-agent`, `check` e `report` na
  fase `verify`. O build falha se alguma classe ficar abaixo do mínimo. A classe `DominiosApplication` também conta:
  o teste de T-001 precisa exercitar o `main`.
- **Qualidade estática:** mesmas regras do `modelo-servico-java`. Checkstyle (`check` no `verify`, config em
  `src/main/resources/checkstyle/checkstyle.xml` e `suppressions.xml`) e PMD (`check` com `failOnViolation`,
  `minimumTokens` 30, cache de análise e relatório no `verify`, ruleset em `src/main/resources/pmd/ruleset.xml`),
  os dois com `skip` por `${in-development}`. O Surefire também respeita `${in-development}`, como no modelo.
  Exclusões de código gerado usam o padrão genérico `**/gen/**`; supressões específicas do modelo que não se
  aplicam aqui ficam de fora. Os arquivos copiados não podem conter nada que identifique a origem.
- **Prova:** o `testCommand` do onp-spec é `node scripts/surefire-tap.mjs`. O script roda `./mvnw -B verify`
  (`mvnw.cmd` no Windows), com a saída do Maven no stderr, e converte `target/surefire-reports/TEST-*.xml` em TAP no
  stdout. Se o build falhar em algum gate (cobertura, Checkstyle ou PMD), todos os testes saem como `not ok`, porque
  um critério não está provado com o build quebrado. O Surefire grava o `@DisplayName` no XML
  (`usePhrasedTestCaseMethodName`). Teste pulado vira `# SKIP` e não prova critério.

## 10. Operação e observabilidade

Sem implantação (Q-001): o serviço roda em localhost pelo IntelliJ IDEA ou com `./mvnw spring-boot:run`, na porta
padrão 8080. Sem Actuator. Logs padrão do Spring Boot, sem dados sensíveis.

## 11. Reversão e recuperação

Sem dados persistidos: reverter é implantar a versão anterior. Gatilho: a API cliente reportar dado errado ou
indisponibilidade após uma versão nova.

## 12. Métricas de sucesso

| Indicador | Meta | Medição |
|---|---|---|
| Critérios provados | 6 de 6 com PASS | `onp-spec verify` |
| Cobertura por classe (instruções e branches) | ≥ 50% | JaCoCo no build |
| Audit | Saída 0 | `onp-spec audit --ci` |

## 13. Glossário e domínios

- **Domínio:** lista fixa de valores de referência (aqui, `cores` e `uf`).
- **UF:** unidade federativa (26 estados e o Distrito Federal).
- **Código IBGE:** código numérico de 2 dígitos da UF definido pelo IBGE.

## 14. Alternativas e decisões

Resumo no [ADR](adr.md#alternativas-consideradas): dados em memória, UUIDs fixos, repositório público e conversor
Surefire → TAP. Suposições ASM-001 a ASM-006 confirmadas pelo cliente em 2026-12-16.

## 15. Dependências e compatibilidade

| Item | Versão | Confirmação |
|---|---|---|
| Java | 25 (LTS) | OpenJDK 25.0.4.1 instalado na máquina |
| Spring Boot | 4.2.0 | Versão final no Maven Central (`spring-boot-starter-parent`), consultado em 2026-12-16 |
| Maven | 3.9.16 via Maven Wrapper 3.3.4 | Maven Central, 2026-12-16; o Maven não está instalado na máquina |
| JaCoCo | 0.8.16 | Maven Central, 2026-12-16 |
| maven-surefire-plugin | 3.7.0 | Maven Central, 2026-12-16 |
| maven-pmd-plugin / PMD | 3.28.0 / 7.30.0 | Maven Central, 2026-12-16 (as versões do modelo não suportam Java 25) |
| maven-checkstyle-plugin / Checkstyle | 3.6.0 / 14.5.0 | Maven Central, 2026-12-16 (Checkstyle atualizado para ler Java 25) |
| Node.js | ≥ 18 | Usado só pelo onp-spec e pelo conversor TAP, não pela aplicação |

## 16. Performance e capacidade

Dados em memória (38 registros), sem I/O por requisição. Não há meta de latência no pedido nem medição; não se
inventam números. Se a API cliente tiver requisito de latência, ele entra como novo critério.

## 17. Migração e implantação

Não há migração: é o primeiro serviço do repositório e não há dados persistidos. Sem implantação (Q-001): o projeto
abre no IntelliJ IDEA como projeto Maven; a pasta `.idea/` fica fora do Git e a configuração de execução vem
versionada em `.run/`.

## 18. Perguntas e suposições

Ver [spec](spec.md#suposições): ASM-001 a ASM-006 (confirmadas em 2026-12-16) e Q-001 (respondida em 2026-12-16) (ambiente de implantação). Nenhuma
interferência em domínio anterior: estes são os primeiros domínios do projeto.

## 19. Marcos e acompanhamento

1. Aprovação das suposições → spec `pronta` (feito em 2026-12-16).
2. T-001 concluída (build verde e conversor TAP funcionando).
3. T-002 e T-003 concluídas → `verify` e `audit --ci` limpos → spec `auditada`.

## 20. Revisão e rastreabilidade

PRD (requisitos) → ADR (decisões 1 a 4) → TDD (seções 5 e 9) → spec (US-001, US-002; AC-001 a AC-006) → tarefas
(T-001 a T-003) → testes (`@spec:AC-xxx`). Revisor: dono do repositório; suposições confirmadas em 2026-12-16.

Estrutura baseada no [Technical Design Doc Creator, Tech Leads Club](https://github.com/tech-leads-club/agent-skills/blob/main/packages/skills-catalog/skills/%28creation%29/create-technical-design-doc/SKILL.md); texto e requisitos de rastreabilidade adaptados para este projeto.
