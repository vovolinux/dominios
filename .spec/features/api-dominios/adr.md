<!-- onp-spec:documentation-contract=v1 -->

# ADR: api dominios

> feature: api-dominios
> status: revisado

[PRD](prd.md) · [TDD](design.md) · [Spec](spec.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)

## Identificação e contexto

- **Decisões:** (1) dados fixos em memória, sem banco; (2) UUIDs fixos publicados no contrato; (3) repositório
  público; (4) prova dos critérios por relatório do Surefire convertido em TAP; (5) qualidade com as regras de
  JaCoCo, Checkstyle e PMD do `modelo-servico-java`, em versões que suportam Java 25; (6) branch
  `feat/api-dominios` a partir da `dev`, com PR para a `dev`.
- **Responsável:** dono do repositório `vovolinux/dominios`. Data: 2026-12-16. Domínios: `cores`, `uf`.
- **Requisitos atendidos:** "Sem banco de dados", "id com UUID PK", "Repositório privado no GitHub" (revisto) e o
  gate da constituição P-001 ([PRD](prd.md#requisitos-e-prioridades)).

## Restrições e regras anteriores

Não há ADR anterior no projeto. Valem a constituição (P-001 e P-002) e o pedido do cliente: Java 25, Spring Boot
4.2.0, Maven, sem banco e cobertura de 50%.

## Alternativas consideradas

| Decisão | Alternativa | Benefício | Custo / limitação | Escolha |
|---|---|---|---|---|
| Armazenamento | Constantes Java imutáveis em memória | Sem infraestrutura; dados versionados com o código | Mudar a lista exige nova versão | **Escolhida** |
| Armazenamento | Arquivo JSON/CSV em `resources` | Edição sem mexer em Java | Mais código de leitura e validação para 38 registros | Descartada |
| Armazenamento | Banco (H2 ou outro) | Permitiria cadastro | Proibido pelo pedido ("Sem banco de dados") | Descartada |
| Identificador | UUID fixo por item, escrito no código | Estável entre reinícios e versões; a API cliente pode gravá-lo | Precisa ser mantido à mão | **Escolhida** |
| Identificador | UUID gerado ao subir o serviço | Nenhum trabalho manual | Muda a cada reinício: inútil para quem grava o id | Descartada |
| Identificador | UUID v5 derivado do nome | Determinístico | Renomear um item mudaria o id | Descartada |
| Repositório | Público, com `main` protegida por ruleset | Proteção gratuita na conta Free | Código e specs visíveis a todos | **Escolhida pelo cliente** |
| Repositório | Privado (pedido original) | Sigilo | Conta Free não protege a `main` de repositório privado | Descartada pelo cliente |
| Prova no `verify` | Script Node que converte `TEST-*.xml` do Surefire em TAP | Prova por teste, sem dependência nova | Um script a manter | **Escolhida** |
| Prova no `verify` | Reporter `exitcode` do onp-spec | Nenhum código extra | Sem granularidade por critério (prova fraca) | Descartada |

## Decisão e justificativa

1. **Dados em memória:** o pedido proíbe banco e os dados são pequenos e estáveis.
2. **UUIDs fixos:** o cliente pediu "id com UUID PK". Sem banco, a única forma de o id funcionar como chave para a
   API cliente é ser constante. Os valores estão no [TDD](design.md#5-solução-e-arquitetura).
3. **Repositório público:** decisão explícita do cliente em 2026-12-16, que substitui o "Repositório privado" do
   pedido.
4. **Surefire → TAP:** o onp-spec lê TAP, Vitest ou Jest; o conversor mantém a prova por critério (`@spec:AC-xxx`
   no `@DisplayName`).
5. **Qualidade:** o cliente pediu as mesmas regras do `modelo-servico-java`. As regras são copiadas; só as versões
   dos plugins mudam, porque as do modelo não leem Java 25.
6. **Branches:** a `main` só aceita PR; o trabalho entra pela `feat/api-dominios`, derivada da `dev`.
7. **Código Java:** os padrões de código do `modelo-servico-java` não são usados; o código segue boas práticas atuais
   e recursos recentes do Java 25 ([TDD](design.md#práticas-de-implementação-java-25)).

As suposições ASM-001 e ASM-004, das quais dependem as decisões 2 e 4, foram confirmadas em 2026-12-16
([spec.md](spec.md#suposições)).

## Consequências e riscos

- Mudar a lista exige nova versão e implantação, o que é aceitável para domínios estáveis.
- Remover ou renomear um item publicado pode quebrar a API cliente: exige decisão explícita.
- Repositório público expõe código e specs; não há segredos (sem autenticação e sem banco).
- Detalhes em [TDD, seção 6](design.md#6-riscos-e-mitigação).

## Validade, revisão e substituição

Revisar se surgir a necessidade de cadastro em tempo de execução, consulta por item, autenticação ou fonte externa
dos dados. Um novo ADR substitui este; este fica preservado.

## Respostas e aprovação

| Pergunta | Resposta literal | Origem | Data | Documentos afetados |
|---|---|---|---|---|
| Repositório privado ou público? | "Manter público" | AskUserQuestion na sessão | 2026-12-16 | PRD, ADR |
| Formato do cadastro de cores | "Proponha uma lista, cadastro deve ter id com UUID PK e nome da cor" | AskUserQuestion na sessão | 2026-12-16 | PRD, TDD, spec |
| Autenticação | "Sem autenticação" | AskUserQuestion na sessão | 2026-12-16 | TDD, spec |
| Formato, ordem e caminhos | "ordenar por sigla, prefixo /api/v1 para os dois, cores ordenar por nome" | AskUserQuestion na sessão | 2026-12-16 | PRD, TDD, spec |
| Implantação (Q-001) | "Não precisa implantar. Apenas criar o projeto para eu executar em localhost com o IntelliJ IDEA" | AskUserQuestion na sessão | 2026-12-16 | TDD, spec |
| Fluxo de branches | "Feature a partir da dev" | AskUserQuestion na sessão | 2026-12-16 | TDD, tarefas |
| Execução das tarefas | "Sequencial nesta sessão" | AskUserQuestion na sessão | 2026-12-16 | TDD, tarefas |
| Qualidade estática | "Cobertura + Checkstyle + PMD" | AskUserQuestion na sessão | 2026-12-16 | TDD, tarefas |
| Padrões de código Java | "não use os padrões de implementação de código Java do modelo-servico-java. Implemente conforme seu conhecimento e utilizando melhores práticas e recursos excluisivos e novos do Java 25" | Mensagem do cliente na sessão | 2026-12-16 | TDD, ADR, tarefas |
| Push e PR ao final | "Push e PR para a dev" | AskUserQuestion na sessão | 2026-12-16 | TDD, tarefas |
| Documentação de uso | "README.md com requisitos, como abrir e rodar no IntelliJ IDEA e pelo mvnw, os endpoints com exemplos e como rodar os testes, e também uma configuração de execução versionada em .run/, que aparece pronta no IntelliJ." | AskUserQuestion na sessão | 2026-12-16 | TDD, tarefas |
| Identificação no pom.xml | "br.com.vovolinux:dominios:0.0.1 sem sufixo SNAPSHOT, com nome "API de Domínios"" | AskUserQuestion na sessão | 2026-12-16 | TDD, tarefas |
| Import de módulo (JEP 511) | "Usar import module" | AskUserQuestion na sessão | 2026-12-16 | TDD |
| Cobertura | "Mesmas regras e comportamento de modelo-servico-java, só que com ratio de 50%" | AskUserQuestion na sessão | 2026-12-16 | TDD, spec, tarefas |
