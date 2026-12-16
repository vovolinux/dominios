<!-- onp-spec:documentation-contract=v1 -->

# PRD: api dominios

> feature: api-dominios
> status: revisado

[ADR](adr.md) · [TDD](design.md) · [Spec](spec.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)

## Pedido original do cliente

> CONTEXTO: Preciso de uma api de domínios para consulta externa feita por outra API, para fornecer os domínios Cores e UF. OBJETIVOS: Criar um serviço de backend com Java para fornecer 2 endpoints de consulta: /cores e /uf. ESPECIFICAÇÃO TÉCNICA: Repositório privado no GitHub; Spring Boot 4.2.0; Java 25; Maven; Testes automatizados com 50% de cobertura; Sem banco de dados.

Origem: mensagem do cliente (dono do repositório `vovolinux/dominios`) na sessão de 2026-12-16.

## Problema, público e contexto

**Palavras do cliente:** uma "api de domínios para consulta externa feita por outra API", com os domínios Cores e UF.

**Interpretação da equipe:** o público é outra API (consumo máquina a máquina), não uma pessoa. Ela precisa de
listas de referência estáveis para preencher combos, validar valores e guardar o identificador escolhido. Por isso o
`id` de cada item precisa ser o mesmo em todas as consultas e versões (ver [ASM-001](spec.md#suposições)).

## Resultados desejados e métricas

| Resultado | Linha de base | Meta | Fonte da medida |
|---|---|---|---|
| A API cliente obtém as listas de cores e de UFs por HTTP | Não existe serviço | `GET /api/v1/cores` e `GET /api/v1/uf` respondem 200 com as listas completas | Testes AC-001 a AC-006 (`onp-spec verify`) |
| Os dados de UF batem com o IBGE | — | 27 UFs com código, sigla e nome iguais à API de localidades do IBGE | Teste AC-004 e [research.md](research.md) |
| Cobertura de testes automatizados | — | ≥ 50% por classe (instruções e branches), com o build falhando abaixo disso | Relatório JaCoCo no `mvnw verify` |

Métricas de uso (volume de chamadas, latência em produção) não se aplicam: o serviço roda só em localhost
([Q-001](spec.md#perguntas-em-aberto)).

## Requisitos e prioridades

| Requisito | Palavras do cliente / origem | Prioridade | Critérios na spec |
|---|---|---|---|
| Endpoint `/api/v1/cores` com id (UUID) e nome, em ordem de nome | "2 endpoints de consulta: /cores e /uf"; "cadastro deve ter id com UUID PK e nome da cor" (resposta de 2026-12-16) | Alta | AC-001, AC-002, AC-003 |
| Lista de cores básicas genéricas | Resposta "Cores básicas genéricas" (2026-12-16); lista proposta pela equipe | Alta | AC-001 |
| Endpoint `/api/v1/uf` com id (UUID), código IBGE, sigla e nome, em ordem de sigla | "Id com UUID, código IBGE, sigla e nome" (resposta de 2026-12-16) | Alta | AC-004, AC-005, AC-006 |
| Java 25, Spring Boot 4.2.0, Maven | Especificação técnica do pedido | Alta | Verificado no build ([design.md](design.md#15-dependências-e-compatibilidade)) |
| Checkstyle e PMD com as regras do `modelo-servico-java` | "Cobertura + Checkstyle + PMD" (resposta de 2026-12-16) | Alta | Gates no build ([design.md](design.md#9-estratégia-de-testes)) |
| Testes automatizados com 50% de cobertura | Especificação técnica do pedido | Alta | Gate JaCoCo no build ([design.md](design.md#9-estratégia-de-testes)) |
| Sem banco de dados | Especificação técnica do pedido | Alta | Dados fixos em memória ([adr.md](adr.md)) |
| Sem autenticação | Resposta "Sem autenticação" (2026-12-16) | Alta | Endpoints abertos ([design.md](design.md#8-segurança-e-privacidade)) |
| Repositório no GitHub | "Repositório privado no GitHub"; decisão posterior: manter público (2026-12-16) | Alta | [adr.md](adr.md#respostas-e-aprovação) |

## Escopo e exclusões

**Dentro:** README em PT-BR e configuração de execução do IntelliJ em `.run/`; serviço Spring Boot com `GET /api/v1/cores` e `GET /api/v1/uf`, dados fixos em memória, testes automatizados com gate
de cobertura e integração com o `onp-spec verify`.

**Fora:** cadastro, alteração ou exclusão de itens; consulta por item (`/uf/{sigla}`) e filtros; paginação;
autenticação; banco de dados; implantação, Docker e pipeline de CI; CORS para navegador. Ver
[spec.md](spec.md#fora-de-escopo).

## Regras de produto e domínios

- Domínios afetados: `cores` e `uf`. São os primeiros do projeto; não há PRD/ADR anterior que os restrinja.
- O `id` de um item, depois de publicado, não muda: a API cliente pode tê-lo gravado.
- Os dados de UF seguem o IBGE (fonte e data em [research.md](research.md)).
- A constituição do projeto vale: P-001 (todo critério com prova executável) e P-002 (sem segredos no código).

## Dependências, riscos e suposições

- Dependências: Java 25, Spring Boot 4.2.0 e Maven 3.9 pelo Maven Wrapper (sem Maven instalado na máquina).
- Risco: a API cliente gravar ids e a lista mudar depois. Mitigação: ids fixos e documentados no
  [TDD](design.md#5-solução-e-arquitetura); remover item vira decisão de cliente.
- Risco: a lista de cores proposta não servir ao uso real. Mitigação: aprovação explícita antes da implementação
  ([ASM-005](spec.md#suposições)).
- Suposições ASM-001 a ASM-006 confirmadas em 2026-12-16 ([spec.md](spec.md#suposições)).

## Validação com o cliente

| Pergunta | Resposta literal | Origem | Data |
|---|---|---|---|
| Repositório: o pedido diz privado, mas ele foi tornado público para proteger a `main` | "Manter público" | AskUserQuestion na sessão | 2026-12-16 |
| Quais cores o `/cores` deve devolver? | "Proponha uma lista, cadastro deve ter id com UUID PK e nome da cor" | AskUserQuestion na sessão | 2026-12-16 |
| Que dados cada item do `/uf` deve ter? | "Id com UUID, código IBGE, sigla e nome" | AskUserQuestion na sessão | 2026-12-16 |
| A API cliente precisa se autenticar? | "Sem autenticação" | AskUserQuestion na sessão | 2026-12-16 |
| O que "Cores" significa? | "Cores básicas genéricas" | AskUserQuestion na sessão | 2026-12-16 |
| groupId e pacote base | "br.com.vovolinux.dominios" | AskUserQuestion na sessão | 2026-12-16 |

| Lista de cores (ASM-005) | "Aprovo a lista" | AskUserQuestion na sessão | 2026-12-16 |
| Formato, ordem e caminhos (ASM-001, 002, 003, 006) | "ordenar por sigla, prefixo /api/v1 para os dois, cores ordenar por nome" | AskUserQuestion na sessão | 2026-12-16 |
| Cobertura (ASM-004) | "Mesmas regras e comportamento de modelo-servico-java, só que com ratio de 50%" | AskUserQuestion na sessão | 2026-12-16 |
| Implantação (Q-001) | "Não precisa implantar. Apenas criar o projeto para eu executar em localhost com o IntelliJ IDEA" | AskUserQuestion na sessão | 2026-12-16 |
| Fluxo de branches | "Feature a partir da dev" | AskUserQuestion na sessão | 2026-12-16 |
| Execução das tarefas | "Sequencial nesta sessão" | AskUserQuestion na sessão | 2026-12-16 |
| Qualidade além da cobertura | "Cobertura + Checkstyle + PMD" | AskUserQuestion na sessão | 2026-12-16 |
| Padrões de código Java | "não use os padrões de implementação de código Java do modelo-servico-java. Implemente conforme seu conhecimento e utilizando melhores práticas e recursos excluisivos e novos do Java 25" | Mensagem do cliente na sessão | 2026-12-16 |
| Push e PR ao final | "Push e PR para a dev" | AskUserQuestion na sessão | 2026-12-16 |
| Documentação de uso | "README.md com requisitos, como abrir e rodar no IntelliJ IDEA e pelo mvnw, os endpoints com exemplos e como rodar os testes, e também uma configuração de execução versionada em .run/, que aparece pronta no IntelliJ." | AskUserQuestion na sessão | 2026-12-16 |
| Identificação no pom.xml | "br.com.vovolinux:dominios:0.0.1 sem sufixo SNAPSHOT, com nome "API de Domínios"" | AskUserQuestion na sessão | 2026-12-16 |
| Import de módulo (JEP 511) | "Usar import module" | AskUserQuestion na sessão | 2026-12-16 |
| Ajustar o glob do P-002 para Java | "Ajustar para Java" | AskUserQuestion na sessão | 2026-12-16 |
