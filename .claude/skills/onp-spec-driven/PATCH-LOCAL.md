# Patch local na onp-spec-driven

Alteração feita neste workspace sobre a versão 4.0.0 da skill. Não faz parte da versão oficial: uma
atualização da skill a desfaz. Reaplique depois de atualizar ou proponha a mudança ao autor.

## 2026-12-04: status da spec fora da impressão digital da governança

**Arquivo:** `scripts/lib/src/core/governance.js`, função `snapshot`, junto da normalização do `tasks.md`.

```js
// PATCH LOCAL (ver PATCH-LOCAL.md): o status do cabeçalho da spec (rascunho → … → auditada) é progresso,
// não escopo. Só a primeira linha "> status:" do spec.md; status de PRD/ADR/design continua contando.
if (name === 'spec.md') content = content.replace(/^>\s*status:.*$/m, '> status: [estado]');
```

**Por quê:** a impressão digital que trava revisões e decisões de impacto incluía a linha `> status:` do
`spec.md`. Cada troca de status (`implementada`, `auditada`) invalidava as revisões de todas as features do
projeto e reabria as decisões do cliente sem nenhuma mudança de contrato. O motor já ignorava, pelo mesmo
motivo, o status das tarefas no `tasks.md`.

**Alcance:**

- Só a primeira linha `> status:` do `spec.md`, que é o cabeçalho. O restante da spec (histórias, critérios,
  suposições, perguntas e a coluna Status delas) continua contando.
- O status de `prd.md`, `adr.md` e `design.md` continua contando, porque ali ele marca aceite de decisão.
- A auditoria continua lendo o status da spec diretamente para as regras dela.
- `core/executor.js` (frescor de planos) não foi alterado.

**Efeito único ao aplicar:** a impressão digital de todas as features muda uma vez; revisões e decisões
existentes precisam ser registradas de novo nessa ocasião.
