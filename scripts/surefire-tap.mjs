#!/usr/bin/env node
// Roda o build Maven (testes e gates de qualidade) e converte os relatórios do Surefire em TAP.
//
// Usado como "testCommand" do onp-spec: o TAP sai no stdout e a saída do Maven vai para o stderr.
// O título de cada teste é o @DisplayName, que carrega a tag @spec:AC-xxx.
// Se o build falhar (teste, cobertura, Checkstyle ou PMD), todos os testes saem como "not ok":
// nenhum critério fica provado com o build quebrado.
//
// Uso: node scripts/surefire-tap.mjs [argumentos extras do Maven]

import { spawnSync } from 'node:child_process';
import { existsSync, readdirSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const relatorios = path.join(raiz, 'target', 'surefire-reports');
const windows = process.platform === 'win32';

const ENTIDADES = { '&lt;': '<', '&gt;': '>', '&quot;': '"', '&apos;': "'", '&amp;': '&' };

function decodificar(texto) {
  return texto
    .replace(/&#x([0-9a-f]+);/gi, (_, hex) => String.fromCodePoint(Number.parseInt(hex, 16)))
    .replace(/&#(\d+);/g, (_, dec) => String.fromCodePoint(Number.parseInt(dec, 10)))
    .replace(/&(lt|gt|quot|apos|amp);/g, (entidade) => ENTIDADES[entidade]);
}

function atributo(tag, nome) {
  const achado = tag.match(new RegExp(`\\s${nome}="([^"]*)"`));
  return achado ? decodificar(achado[1]) : '';
}

/** Lê os casos de teste de um TEST-*.xml: título, se falhou e se foi pulado. */
export function lerCasos(xml) {
  const casos = [];
  const padrao = /<testcase\b([^>]*?)(\/>|>([\s\S]*?)<\/testcase>)/g;
  for (const [, atributos, , corpo = ''] of xml.matchAll(padrao)) {
    casos.push({
      titulo: atributo(` ${atributos}`, 'name').replace(/\s+/g, ' ').trim(),
      falhou: /<(failure|error)\b/.test(corpo),
      pulado: /<skipped\b/.test(corpo),
    });
  }
  return casos;
}

/** Monta o TAP. Com o build quebrado, todo caso vira "not ok". */
export function paraTap(casos, codigoBuild) {
  const linhas = ['TAP version 13'];
  if (casos.length === 0) {
    linhas.push('1..1', `not ok 1 - nenhum relatório de teste do Surefire (código do build: ${codigoBuild})`);
    return linhas.join('\n');
  }
  linhas.push(`1..${casos.length}`);
  casos.forEach((caso, indice) => {
    const numero = indice + 1;
    if (caso.pulado) {
      linhas.push(`ok ${numero} - ${caso.titulo} # SKIP`);
    } else if (caso.falhou || codigoBuild !== 0) {
      const motivo = !caso.falhou ? ` (build falhou com código ${codigoBuild})` : '';
      linhas.push(`not ok ${numero} - ${caso.titulo}${motivo}`);
    } else {
      linhas.push(`ok ${numero} - ${caso.titulo}`);
    }
  });
  return linhas.join('\n');
}

function rodarBuild(argumentosExtras) {
  const comando = windows ? 'mvnw.cmd' : './mvnw';
  const resultado = spawnSync(comando, ['-B', 'clean', 'verify', ...argumentosExtras], {
    cwd: raiz,
    shell: windows,
    stdio: ['ignore', process.stderr, process.stderr],
  });
  if (resultado.error) {
    process.stderr.write(`não consegui rodar ${comando}: ${resultado.error.message}\n`);
    return 1;
  }
  return resultado.status ?? 1;
}

function lerRelatorios() {
  if (!existsSync(relatorios)) return [];
  return readdirSync(relatorios)
    .filter((arquivo) => /^TEST-.*\.xml$/.test(arquivo))
    .sort()
    .flatMap((arquivo) => lerCasos(readFileSync(path.join(relatorios, arquivo), 'utf-8')));
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const codigoBuild = rodarBuild(process.argv.slice(2));
  process.stdout.write(`${paraTap(lerRelatorios(), codigoBuild)}\n`);
  process.exitCode = codigoBuild;
}
