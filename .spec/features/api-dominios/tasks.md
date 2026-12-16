<!-- onp-spec:documentation-contract=v1 -->

# Tasks: Api dominios

> feature: api-dominios

<!--
  Status: pendente | em-andamento | concluida
    (atalho: `onp-spec tarefa <feature> <T-xxx> <status>`)
-->

## T-001 — Criar o projeto Spring Boot e ligar o verify do onp-spec [concluida]

- Refs: US-001, US-002
- Arquivos: pom.xml, mvnw, mvnw.cmd, .gitattributes, .mvn/wrapper/maven-wrapper.properties, .gitignore, src/main/java/br/com/vovolinux/dominios/DominiosApplication.java, src/main/resources/application.properties, src/main/resources/checkstyle/checkstyle.xml, src/main/resources/checkstyle/suppressions.xml, src/main/resources/pmd/ruleset.xml, src/test/java/br/com/vovolinux/dominios/DominiosApplicationTest.java, scripts/surefire-tap.mjs, onpspec.config.json
- Notas: Projeto `br.com.vovolinux:dominios:0.0.1` ("API de Domínios"). Java 25, Spring Boot 4.2.0, Maven Wrapper 3.3.4 com Maven 3.9.16, JaCoCo 0.8.16 com as regras do TDD seção 9 (por classe, `INSTRUCTION` e `BRANCH` ≥ 0.50, `check` no `verify`); o teste da aplicação precisa exercitar o `main`, Surefire 3.7.0 com `usePhrasedTestCaseMethodName`. Checkstyle e PMD com as regras do `modelo-servico-java` (TDD seção 9), sem nada que identifique a origem; `skip` por `${in-development}`. `.gitignore` inclui `target/` e `.idea/`. Conversor TAP lê `target/surefire-reports/TEST-*.xml`. Ajustar `testGlobs`/`srcGlobs` do `onpspec.config.json` para `src/test/java/**` e `src/main/java/**`. Código conforme TDD seção 5, "Práticas de implementação (Java 25)". O conversor TAP roda o `mvnw` e marca tudo como `not ok` se o build falhar. Bloqueia T-002 e T-003.

## T-002 — Endpoint de cores [concluida]

- Refs: US-001, AC-001, AC-002, AC-003
- Arquivos: src/main/java/br/com/vovolinux/dominios/cor/Cor.java, src/main/java/br/com/vovolinux/dominios/cor/CatalogoCores.java, src/main/java/br/com/vovolinux/dominios/cor/CorController.java, src/test/java/br/com/vovolinux/dominios/cor/CorControllerTest.java, src/test/java/br/com/vovolinux/dominios/cor/CorTest.java
- Notas: depende de T-001. Dados e ids exatamente como na tabela do TDD; ordem por nome. Executa depois de T-001, antes de T-003.

## T-003 — Endpoint de UFs [concluida]

- Refs: US-002, AC-004, AC-005, AC-006
- Arquivos: src/main/java/br/com/vovolinux/dominios/uf/Uf.java, src/main/java/br/com/vovolinux/dominios/uf/CatalogoUfs.java, src/main/java/br/com/vovolinux/dominios/uf/UfController.java, src/test/java/br/com/vovolinux/dominios/uf/UfControllerTest.java, src/test/java/br/com/vovolinux/dominios/uf/UfTest.java
- Notas: depende de T-001. Dados do IBGE e ids exatamente como na tabela do TDD; ordem por sigla. Executa depois de T-002.

## T-004 — Documentar o uso e a execução no IntelliJ [concluida]

- Refs: US-001, US-002
- Arquivos: README.md, .run/DominiosApplication.run.xml
- Notas: depende de T-002 e T-003. README em PT-BR com requisitos (Java 25), como abrir e rodar no IntelliJ IDEA e pelo `mvnw`, os endpoints com exemplos de resposta e como rodar os testes e o `onp-spec verify`. Configuração de execução do IntelliJ para `DominiosApplication`. Sem referência ao projeto de origem das regras de build.

## Documentos relacionados

[PRD](prd.md) · [ADR](adr.md) · [TDD](design.md) · [Spec](spec.md) · [Pesquisa](research.md)
