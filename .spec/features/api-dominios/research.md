<!-- onp-spec:documentation-contract=v1 -->

# Pesquisa de produto: api dominios

> feature: api-dominios
> status: revisado

[PRD](prd.md) · [ADR](adr.md) · [TDD](design.md) · [Spec](spec.md) · [Tarefas](tasks.md)

## Pergunta e hipótese

**Pergunta:** que conteúdo os domínios Cores e UF devem ter para servir a outra API?

**Hipóteses falsificáveis:**

- H1: os dados oficiais de UF (código, sigla e nome) podem ser obtidos de fonte primária do IBGE e somam 27 unidades.
  Falsifica-se se a fonte trouxer outra contagem ou outros códigos.
- H2: existe uma lista normativa de cores que serviria como domínio. Falsifica-se se não houver fonte primária
  publicada com a lista.

**Decisão informada:** conteúdo fixo dos endpoints `/uf` e `/cores`.

## Concorrentes e alternativas

| Produto / alternativa | Comportamento observado | Fonte primária | Data da consulta | Limitações |
|---|---|---|---|---|
| API de localidades do IBGE (`/api/v1/localidades/estados`) | Devolve 27 UFs com `id` (código IBGE), `sigla`, `nome` e região | https://servicodados.ibge.gov.br/api/v1/localidades/estados | 2026-12-16 | Serviço externo: a API cliente dependeria da disponibilidade do IBGE; não tem UUID |
| Cor ou raça do IBGE | 5 categorias (Amarela, Branca, Indígena, Parda, Preta) | Classificação do IBGE (não consultada nesta pesquisa) | 2026-12-16 | Descartada: o cliente escolheu "Cores básicas genéricas" |
| Cores de veículo (registro RENAVAM) | Normas do CONTRAN citam a cor registrada no RENAVAM e uma cor "Fantasia" | Busca em gov.br (portarias e deliberações do CONTRAN/SENATRAN) | 2026-12-16 | A tabela de cores não apareceu em fonte primária; descartada pela escolha do cliente |
| Fazer nada (cada API mantém suas listas) | — | — | — | Duplica dados e permite divergência entre sistemas |

## Evidências e dados

- **UF (H1 confirmada):** a API do IBGE devolveu 27 registros. Códigos: RO 11, AC 12, AM 13, RR 14, PA 15, AP 16,
  TO 17, MA 21, PI 22, CE 23, RN 24, PB 25, PE 26, AL 27, SE 28, BA 29, MG 31, ES 32, RJ 33, SP 35, PR 41, SC 42,
  RS 43, MS 50, MT 51, GO 52, DF 53. A tabela completa com nomes está no [TDD](design.md#5-solução-e-arquitetura).
- **Cores (H2 inconclusiva):** a busca não encontrou a tabela de cores do RENAVAM em fonte primária. Como o cliente
  escolheu cores genéricas, não há norma a seguir; a lista abaixo é proposta da equipe, sem lastro normativo.

## Viabilidade matemática e estatística

Não aplicável: não há experimento, taxa ou amostra a medir. O volume de dados é fixo e pequeno (11 cores e 27 UFs),
com custo de operação desprezível e sem dependência externa em tempo de execução.

## Proposta e alternativas ao pedido

**UF:** copiar para o serviço os dados do IBGE consultados em 2026-12-16 e acrescentar um UUID fixo por UF. Não
consultar o IBGE em tempo de execução: o pedido exclui banco e dependências, e os dados mudam raramente.

**Cores (proposta para aprovação, ASM-005):** 11 cores básicas, em nome masculino singular:

Amarelo, Azul, Branco, Cinza, Laranja, Marrom, Preto, Rosa, Roxo, Verde, Vermelho.

Alternativa: o cliente fornecer outra lista. A proposta não muda o escopo, só preenche o conteúdo pedido.

## Decisão e experimento

| Decisão | Resposta literal | Origem | Data |
|---|---|---|---|
| Significado de "Cores" | "Cores básicas genéricas" | AskUserQuestion na sessão | 2026-12-16 |
| Campos de UF | "Id com UUID, código IBGE, sigla e nome" | AskUserQuestion na sessão | 2026-12-16 |
| Lista de cores | "Aprovo a lista" | AskUserQuestion na sessão | 2026-12-16 |

Validação: os testes AC-001 e AC-004 conferem o conteúdo publicado contra as tabelas do [TDD](design.md).
