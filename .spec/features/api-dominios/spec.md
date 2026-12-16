<!-- onp-spec:documentation-contract=v1 -->

# Spec: Api dominios

> feature: api-dominios
> status: auditada

## Contexto

Outra API precisa consultar as listas de referência de cores e de UFs, com identificadores estáveis, sem manter
cópias próprias.

## Histórias

### US-001 — Consultar as cores

Como API consumidora, quero consultar a lista de cores com id e nome, para preencher e validar campos de cor com um
identificador que não muda.

#### AC-001 — A lista traz todas as cores cadastradas

- **Dado** o serviço de domínios no ar
- **Quando** a API consumidora consulta as cores (`GET /api/v1/cores`)
- **Então** recebe as 11 cores da tabela do TDD, cada uma com id (UUID) e nome (resposta 200 em JSON)

#### AC-002 — As cores vêm em ordem alfabética

- **Dado** o serviço de domínios no ar
- **Quando** a API consumidora consulta as cores
- **Então** os nomes chegam em ordem alfabética, de "Amarelo" a "Vermelho"

#### AC-003 — Cada cor mantém sempre o mesmo id

- **Dado** a tabela de ids publicada no TDD
- **Quando** a API consumidora consulta as cores
- **Então** cada cor vem com o id da tabela (por exemplo, "Azul" vem com `8a135602-4d8d-4292-a26a-3ec4e125fe81`)

### US-002 — Consultar as UFs

Como API consumidora, quero consultar a lista de UFs com id, código IBGE, sigla e nome, para preencher e validar
endereços com dados oficiais e um identificador que não muda.

#### AC-004 — A lista traz as 27 UFs com os dados do IBGE

- **Dado** o serviço de domínios no ar
- **Quando** a API consumidora consulta as UFs (`GET /api/v1/uf`)
- **Então** recebe as 27 UFs, cada uma com id (UUID), código IBGE, sigla e nome iguais à tabela do TDD (resposta 200
  em JSON)

#### AC-005 — As UFs vêm em ordem alfabética de sigla

- **Dado** o serviço de domínios no ar
- **Quando** a API consumidora consulta as UFs
- **Então** as siglas chegam em ordem alfabética, de "AC" a "TO"

#### AC-006 — Cada UF mantém sempre o mesmo id

- **Dado** a tabela de ids publicada no TDD
- **Quando** a API consumidora consulta as UFs
- **Então** cada UF vem com o id da tabela (por exemplo, "GO" vem com `834d415e-10c2-4b6e-8eb8-108e82a6a419`)

## Fora de escopo

- Cadastrar, alterar ou excluir cores e UFs.
- Consultar um item só (ex.: `/uf/GO`), filtrar ou paginar.
- Autenticação e autorização.
- Banco de dados e consulta ao IBGE em tempo de execução.
- Implantação, Docker, Actuator/health check, pipeline de CI e CORS para navegador (Q-001: execução só em localhost).

## Suposições

| ID | Suposição | Status | Resolução |
|---|---|---|---|
| ASM-001 | Os ids são UUIDs fixos, escritos no código e publicados no TDD; não mudam entre reinícios nem versões | confirmada | Cliente aprovou o formato em 2026-12-16 |
| ASM-002 | Cores vêm em ordem alfabética de nome; UFs vêm em ordem alfabética de sigla | confirmada | "ordenar por sigla, prefixo /api/v1 para os dois, cores ordenar por nome" (2026-12-16) |
| ASM-003 | A resposta é um array JSON direto, sem envelope, com campos `id`, `nome` (cores) e `id`, `codigoIbge`, `sigla`, `nome` (UF) | confirmada | Cliente aprovou o formato em 2026-12-16 |
| ASM-004 | "50% de cobertura" segue as regras do `modelo-servico-java`: JaCoCo por classe, instruções e branches com mínimo de 0.50, `check` no `verify` (build falha abaixo disso) | confirmada | "Mesmas regras e comportamento de modelo-servico-java, só que com ratio de 50%" (2026-12-16) |
| ASM-005 | A lista de cores é: Amarelo, Azul, Branco, Cinza, Laranja, Marrom, Preto, Rosa, Roxo, Verde, Vermelho | confirmada | "Aprovo a lista" (2026-12-16) |
| ASM-006 | Os caminhos são `/api/v1/cores` e `/api/v1/uf` | confirmada | "prefixo /api/v1 para os dois" (2026-12-16) |

## Perguntas em aberto

| ID | Pergunta | Status | Resposta |
|---|---|---|---|
| Q-001 | Onde e como o serviço será implantado (porta, container, ambiente)? | respondida | "Não precisa implantar. Apenas criar o projeto para eu executar em localhost com o IntelliJ IDEA" (2026-12-16): sem implantação; execução local na porta padrão 8080 |

## Documentos relacionados

[PRD](prd.md) · [ADR](adr.md) · [TDD](design.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)
