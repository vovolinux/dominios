# Plano de execução: api-dominios

Harness: **claude** · modo: **sequencial** · execução: dominios-api-dominios-mxqp0v1o-16e518f3

Use o plano/tarefas, perguntas, agentes, timers e notificações NATIVOS disponíveis nesta sessão.
Confirme a seleção de tarefas e o custo quando ainda não autorizados. Modelos são resolvidos no catálogo atual do harness; nenhum nome é presumido.

| faixa | tarefa | modelo solicitado | esforço | arquivos |
|---|---|---|---|---|
| sequencial | T-001 — Criar o projeto Spring Boot e ligar o verify do onp-spec | padrão disponível do harness | medium | pom.xml, mvnw, mvnw.cmd, .mvn/wrapper/maven-wrapper.properties, .gitignore, src/main/java/br/com/vovolinux/dominios/DominiosApplication.java, src/main/resources/application.properties, src/main/resources/checkstyle/checkstyle.xml, src/main/resources/checkstyle/suppressions.xml, src/main/resources/pmd/ruleset.xml, src/test/java/br/com/vovolinux/dominios/DominiosApplicationTest.java, scripts/surefire-tap.mjs, onpspec.config.json |
| sequencial | T-002 — Endpoint de cores | padrão disponível do harness | medium | src/main/java/br/com/vovolinux/dominios/cor/Cor.java, src/main/java/br/com/vovolinux/dominios/cor/CatalogoCores.java, src/main/java/br/com/vovolinux/dominios/cor/CorController.java, src/test/java/br/com/vovolinux/dominios/cor/CorControllerTest.java |
| sequencial | T-003 — Endpoint de UFs | padrão disponível do harness | medium | src/main/java/br/com/vovolinux/dominios/uf/Uf.java, src/main/java/br/com/vovolinux/dominios/uf/CatalogoUfs.java, src/main/java/br/com/vovolinux/dominios/uf/UfController.java, src/test/java/br/com/vovolinux/dominios/uf/UfControllerTest.java |
| sequencial | T-004 — Documentar o uso e a execução no IntelliJ | padrão disponível do harness | medium | README.md, .run/DominiosApplication.run.xml |

## Execução

`node .spec/features/api-dominios/execucoes/dominios-api-dominios-mxqp0v1o-16e518f3/executar-tarefas.mjs`

Opções: --listar, --faixa <id>, --seq <T-xxx>, --gate. Retomadas preservam commits, alterações parciais e sessões registradas.
Cada faixa usa worktree e branch próprios; merge é serial e preserva conflitos para revisão. Tarefas só concluem com commit, árvore limpa e gate verificável.
Antes de implementar, revise o impacto em PRDs, ADRs e domínios anteriores. Conflitos pendentes bloqueiam a execução até resposta explícita do cliente.
A 5% ou menos restantes, o executor aguarda o reset e consulta a cota novamente. Sem telemetria inicial, exige uma ponte nativa antes de iniciar; após bloqueio, preserva a espera até leitura fresca. Nunca inventa um saldo.
Progresso sai como eventos no terminal/ledger para o harness nativo. Notificações dependem da preferência do usuário e da capacidade disponível.

## Encerramento

Rode `onp-spec verify api-dominios` e `onp-spec audit --ci`.
Pergunte com a ferramenta nativa se o usuário quer limpar os worktrees usados. Liste com `onp-spec worktrees api-dominios`; remova somente após resposta afirmativa, com `--limpar --confirmar`.
Worktrees sujos, ativos ou não integrados são preservados. Não apague branches automaticamente.
