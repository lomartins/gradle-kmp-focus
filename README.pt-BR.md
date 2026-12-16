# gradle-kmp-focus

[English](README.md) · **Português (Brasil)**

Carregamento focado de projetos para um build Gradle grande de Kotlin Multiplatform, usando
**apenas a API pública `Settings` do Gradle** e nenhum plugin de focus de terceiros.

> **Vai adotar isto em um monorepo de produção?** Leia
> [**`docs/production-adoption.pt-BR.md`**](docs/production-adoption.pt-BR.md): um guia de migração
> em fases e de baixo risco para um build KMP existente com mais de 500 módulos, incluindo o que esta
> prova de conceito *não* cobre.

Um monorepo paga por cada subprojeto em cada invocação. Este repositório é uma prova de conceito
funcional com **515 projetos Gradle reais, configurados de forma independente** (128 features x 4
módulos, mais um hub de plataforma com 2 módulos e um app Android autônomo) em que a pessoa
desenvolvedora pode carregar apenas o que precisa:

```bash
./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest    # configura 6 de 515 projetos
./gradlew jvmTest                                          # configura todos os 515
```

Os dois comandos produzem caminhos de task idênticos e layouts de source set idênticos para os
projetos que têm em comum. O build focado apenas nunca inclui o resto.

| cenário | build completo | build focado | projetos configurados |
| --- | --- | --- | --- |
| Apenas configuração (`focusReport`) | 6,87 s | 743 ms | 515 -> 6 |
| Build up-to-date (`jvmTest`, `jsNodeTest`) | 9,04 s | 1,17 s | 515 -> 6 |
| Compilação a frio (`jvmTest`, `jsNodeTest`) | 9,47 s | 2,74 s | 515 -> 6 |
| Publicação Maven (`publishAllPublicationsToLocalStagingRepository`) | 6,91 s | 860 ms | 515 -> 6 |

Mediana de 5 execuções de cada, em pares alternados completo/focado com a ordem invertida dentro de
cada par, em uma máquina, com build cache e configuration cache desligados. Dados brutos por
execução: `benchmarks/results/runs.csv`. Protocolo completo e ressalvas: `docs/benchmarks.md`.

Os números acima são injetados automaticamente no [README em inglês](README.md) por
`tools/render_results.py` a partir dos CSVs de resultado; esta tradução reproduz os mesmos valores.
Em caso de divergência, o README em inglês e os CSVs são a referência.

> **Como isto se compara ao [Dropbox Focus](https://github.com/dropbox/focus)?** Um A/B pareado
> separado contra o `com.dropbox.focus:focus:0.7.0` publicado está em
> [**`docs/dropbox-focus-comparison.pt-BR.md`**](docs/dropbox-focus-comparison.pt-BR.md): nenhuma
> diferença relevante em builds repetidos naquela fixture, uma etapa de geração de 9122 ms a cada
> vez que o conjunto de focus muda, e o Focus 0.7.0 incapaz de gerar uma seleção no Gradle 9. Grafo
> diferente (514 projetos) e Gradle diferente (8.14.9) em relação à tabela acima, então os dois
> conjuntos de números não são comparáveis.

## O que isto é, de fato

* `build-logic/` - um `Plugin<Settings>` que inclui apenas os projetos solicitados e o fecho
  transitivo de dependências deles, mais o plugin por módulo que declara targets e dependências
  Kotlin. Cerca de 700 linhas de Kotlin, sem nenhuma biblioteca externa de focus.
* `graph/graph.tsv` - a fonte única de verdade para caminhos de projeto, diretórios, plataformas e
  arestas de dependência, consumida tanto pelo plugin de settings quanto pelo plugin de módulo, de
  modo que o conjunto incluído e as dependências declaradas nunca podem divergir.
* `tools/generate_graph.py` - gerador determinístico da árvore de 515 projetos, com um modo
  `--check` que reproduz cada arquivo byte a byte.
* `benchmarks/`, `scripts/`, `tooling/`, `verification/` - o aparato de medição e de prova.

Leia `docs/design.md` para entender como a filtragem funciona, `docs/limitations.md` para saber o
que ela custa e `docs/production-adoption.pt-BR.md` para introduzi-la em um monorepo existente.

## Começo rápido

Requisitos: JDK 17 ou mais novo (aqui foi usado o JDK 21). Nada além disso; o wrapper baixa um
Gradle 9.8.1 com checksum fixado.

```bash
# 1. a árvore está versionada, mas você pode regerá-la de forma determinística
python3 tools/generate_graph.py --features 128 --android-features 2
python3 tools/generate_graph.py --features 128 --android-features 2 --check   # byte a byte

# 2. veja no que uma seleção resulta, sem construir nada
./gradlew -Pfocus=feature-100 focusReport
cat build/focus/projects.txt

# 3. rode os testes multiplataforma reais de uma feature, JVM e JS
./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest :feature-100-test:jsNodeTest

# 4. o grafo é validado, inclusive ciclos e drift de build script
./gradlew graphValidate

# 5. a própria lógica de focus tem testes de unidade
./gradlew --project-dir build-logic test
```

## Como escolher o que carregar

| Entrada | Precedência | Exemplo |
| --- | --- | --- |
| `-Pfocus=` | mais alta | `./gradlew -Pfocus=feature-100,feature-007:api build` |
| variável de ambiente `GRADLE_KMP_FOCUS` | intermediária | `GRADLE_KMP_FOCUS=feature-100 ./gradlew build` |
| `local.focus.properties` (ignorado pelo git) | mais baixa | `focus=feature-100` |
| nada definido | - | build completo |

O arquivo ignorado pelo git existe porque um sync de IDE não passa propriedades de linha de comando:
é assim que a mesma seleção é reproduzida dentro do IntelliJ ou do Android Studio.

Formas de seletor: `feature-100` (a feature inteira), `feature-100:impl` (um módulo),
`:platform-core` (caminho Gradle), `all` (build completo explícito). `-Pfocus.scopes=api,impl`
restringe os seletores que abrangem a feature toda. Toda seleção puxa o fecho transitivo completo de
dependências, inclusive entre features.

Qualquer coisa ambígua ou desconhecida **falha o build** em vez de adivinhar:

```
$ ./gradlew -Pfocus=feature-999 focusReport
> focus: unknown selector 'feature-999' (source: -Pfocus); did you mean: feature-099, feature-009?

$ ./gradlew -Pfocus=feature-100:widget focusReport
> focus: unknown module kind 'widget' in selector 'feature-100:widget'; known kinds: api, impl, test, sample, platform, app

$ ./gradlew -Pfocus.scopes=api focusReport
> focus: focus.scopes was set without a focus selection
```

## O que está provado aqui, e como

Cada afirmação abaixo tem um script que a reproduz e um log em `build/evidence/`.

| Afirmação | Como é provada | Comando |
| --- | --- | --- |
| Projetos fora do fecho nunca são configurados | o próprio build imprime o número de projetos configurados | `./gradlew -Pfocus=feature-100 focusReport` |
| Os build scripts deles nem sequer são lidos | um script não relacionado é envenenado com `error(...)`: o build completo falha, o focado passa, o arquivo é restaurado e reverificado contra o gerador | `scripts/poison_check.sh` |
| A semântica de seleção é fail-closed | 33 testes de unidade sobre seletores malformados, kinds desconhecidos, ciclos, arestas pendentes e autoarestas, caminhos e diretórios duplicados | `./gradlew --project-dir build-logic test` |
| Código multiplataforma real, dois targets testados | `expect`/`actual` resolvidos por target; testes de JVM e JS (Node) ambos rodam, `actual` de Android verificado em um dispositivo | `./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest :feature-100-test:jsNodeTest` |
| O grafo inteiro realmente constrói | 128 tasks `jvmTest`, 1802 tasks acionáveis, todos os 515 projetos configurados | `./gradlew jvmTest` |
| A publicação funciona, e uma folha sozinha não basta | a folha é publicada em um repositório de arquivos local, depois um build consumidor separado falha pela dependência `api` ausente e passa assim que o fecho é publicado em staging | `scripts/publish_check.sh` |
| Um APK Android construído a partir do fecho focado roda em um dispositivo | montado, instalado em um emulador dedicado, iniciado, e as implementações `actual` de Android lidas de volta do logcat | `ANDROID_SERIAL=... scripts/android_check.sh` |
| Funciona em várias versões do Gradle | 8.14.9, 9.6.0, 9.8.1 e 9.9.4, e duas versões do KGP | `scripts/version_matrix.sh` |
| A árvore gerada é reproduzível | `--check` compara cada arquivo gerado byte a byte e sinaliza arquivos inesperados | `python3 tools/generate_graph.py --features 128 --android-features 2 --check` |

### Publicação: uma folha não é um release

`scripts/publish_check.sh` publica `:feature-100-api` em um repositório local de *arquivos* (nada é
enviado para lugar nenhum) e depois o resolve a partir de um **build consumidor separado** que não
sabe nada sobre o produtor:

* publicando em staging apenas a folha: o consumidor falha com
  `Could not find dev.luisamartins.focus:platform:0.1.0`; a aresta `api` está no POM publicado e no
  Gradle Module Metadata, mas a dependência em si nunca foi publicada;
* publicando em staging o fecho focado: o consumidor compila e o teste dele garante que os valores
  transitivos `platform@jvm` e `platform-core@jvm` chegaram.

O Gradle Module Metadata publicado carrega as variantes reais de target
(`jvmApiElements`, `jsApiElements`, ...), então o módulo raiz resolve por plataforma.

## Sync de IDE, medido como proxy via Tooling API

O que é medido é uma busca de modelo pela Tooling API, que é o que uma IDE faz quando sincroniza;
**não** é um sync completo do Android Studio, então trate como proxy.

| modelo | origem da seleção | projetos no modelo | n | mediana | mín. | máx. | MAD |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GradleProject` | nenhuma (build completo) | 516 | 5 | **8,29 s** | 8,25 s | 8,49 s | 20 ms |
| `GradleProject` | linha de comando `-Pfocus=` | 7 | 5 | **364 ms** | 362 ms | 392 ms | 2 ms |
| `GradleProject` | `local.focus.properties`, sem linha de comando | 7 | 5 | **367 ms** | 333 ms | 404 ms | 9 ms |
| `IdeaProject` | nenhuma (build completo) | 516 | 5 | **8,21 s** | 8,07 s | 8,42 s | 15 ms |
| `IdeaProject` | linha de comando `-Pfocus=` | 7 | 5 | **378 ms** | 361 ms | 427 ms | 17 ms |
| `IdeaProject` | `local.focus.properties`, sem linha de comando | 7 | 5 | **362 ms** | 360 ms | 433 ms | 2 ms |

## Versões

Três coisas diferentes costumam ser misturadas na maioria dos textos sobre builds focados. Aqui elas
ficam separadas, e só a terceira é uma medição.

### 1. Piso de API: o que o próprio mecanismo exige

O mecanismo de focus usa apenas API pública e não incubadora. `Settings.include(String)` e
`ProjectDescriptor.setProjectDir(File)` existem desde o Gradle 0.x/1.x; a coisa mais nova que ele
toca é `Settings.getProviders()` (Gradle 6.8), usada para ler a seleção de um jeito correto para o
configuration cache. **Não é a lógica de focus que limita a faixa de versões**; são os plugins de
Kotlin e Android em cima dela.

### 2. Compatibilidade declarada pelos fornecedores: o que JetBrains e Google prometem

O KGP 2.5.0 declara Gradle 8.14-9.8.1 e AGP 8.8.2-9.4.1; o próprio AGP 9.4 exige Gradle 9.6.0+,
Build Tools 36.0.0 e JDK 17+. A interseção disso dá **Gradle 9.6.0-9.8.1 + KGP 2.5.0 + AGP 9.4.1 +
JDK 17+** para um projeto multiplataforma que também mira Android. Este repositório fixa o
**Gradle 9.8.1**, o topo dessa janela, em vez do lançamento mais novo: na data em que isto foi
escrito, o Gradle mais novo (9.9.4) está acima do máximo declarado pelo KGP 2.5.0, e o AGP mais novo
(9.5.3) também está. Isso são *declarações de fornecedor lidas da documentação*, não resultados.
Tabelas e citações: `docs/versions.md`.

### 3. Combinações testadas: o que de fato foi executado aqui

Cada célula abaixo é uma execução real sobre o grafo de 515 projetos, registrada em
`benchmarks/results/version-matrix.csv` por `scripts/version_matrix.sh`. As variações que não foram
executadas dizem isso, em vez de serem inferidas a partir de uma vizinha.

| Gradle | KGP | AGP | testes JVM + JS focados | configuração focada | APK Android focado |
| --- | --- | --- | --- | --- | --- |
| 8.14.9 | 2.5.0 | 8.13.2 | passa | passa | não executado |
| 9.6.0 | 2.4.21 | 9.3.1 | passa | passa | não executado |
| 9.6.0 | 2.5.0 | 9.4.1 | passa | passa | passa |
| 9.8.1 | 2.5.0 | 9.4.1 | passa | passa | passa |
| 9.9.4 | 2.5.0 | 9.4.1 | passa | passa | passa |

## De onde veio o design

Antes de escrever qualquer código, a arte prévia e a superfície de primeira parte foram pesquisadas
em fontes primárias: a implementação real do Dropbox Focus, o userguide e as release notes do Gradle,
e as tabelas de compatibilidade de Kotlin e AGP. Esse documento está publicado como está:

* [`docs/research.md`](docs/research.md) - o que o Dropbox Focus de fato faz, o que o Gradle oferece
  nativamente (Configuration on Demand, Isolated Projects, seletores de task), o piso de API e o
  caminho de adoção. **Pesquisa de escritório: não contém medição nenhuma**, e a matriz de versões
  candidata ali é uma sugestão a verificar, não uma afirmação experimental.
* [`docs/sources.md`](docs/sources.md) - as chaves de citação usadas ao longo dele.

Onde essa pesquisa e os resultados medidos neste repositório discordarem, os resultados medidos
vencem, e `docs/versions.md` é a autoridade sobre o que de fato foi executado.

## Roadmap

O que está entregue e verificado neste repositório, e o que continua deliberadamente em aberto. Tudo
na primeira lista tem evidência bruta versionada em `benchmarks/results/` ou reproduzível por um
script em `scripts/`; nada na segunda lista é afirmado em lugar nenhum destes documentos.

**Entregue**

- [x] Carregamento focado de projetos por um `Plugin<Settings>` sobre API pública do Gradle, sem plugin de terceiros
- [x] 515 projetos configurados independentemente, vindos de um gerador determinístico com `--check` byte a byte
- [x] Fonte única de verdade (`graph/graph.tsv`) compartilhada pelo plugin de settings e pelas declarações de dependência
- [x] Seleção via `-Pfocus`, variável de ambiente e um `local.focus.properties` ignorado pelo git para sync de IDE
- [x] Semântica fail-closed para seletores desconhecidos, kinds desconhecidos, ciclos e arestas pendentes (33 testes de unidade)
- [x] Prova de que build scripts excluídos nunca são lidos (script envenenado falha o build completo e passa no focado)
- [x] Código multiplataforma real com testes de JVM e Kotlin/JS (Node)
- [x] Implementações `actual` de Android verificadas rodando em um dispositivo, APK construído a partir do fecho focado
- [x] **Correção** de publicação em um repositório local de arquivos: repositório só com a folha falha um consumidor independente, com o fecho publicado passa
- [x] **Tempo** de publicação, pareado e com saída verificada: as duas variantes executam 13 tasks e escrevem um repositório de 80 arquivos idêntico byte a byte
- [x] Benchmarks com n=5 pares alternados e invertidos: configuração, up-to-date, compilação a frio, publicação
- [x] Sync de IDE medido como busca de modelo pela Tooling API, explicitamente rotulado como proxy
- [x] Matriz de versões sobre Gradle 8.14.9 / 9.6.0 / 9.8.1 / 9.9.4 e duas versões do KGP, com passa/falha por variação

**Em aberto**

- [ ] **Sync completo do Android Studio.** Os números de IDE aqui são uma busca de modelo pela
      Tooling API. Um sync real do Studio, incluindo indexação, não foi medido, e o proxy não pode ser
      lido como se fosse.
- [ ] **Configuration cache e Isolated Projects.** Os dois ficaram desligados nas medições. Como o
      focus interage com eles, em particular se entradas de configuration cache por seleção anulam o
      ganho para quem troca de seleção com frequência, é algo não medido.
- [ ] **Targets Apple.** Só JVM, JS e Android são exercitados; `iosArm64` e companhia precisam de
      macOS e estão fora de escopo nesta máquina.

## Limites honestos

O focus remove projetos do build, então tasks agregadoras ficam parciais e o CI precisa rodar sem
focus. O build cache e o configuration cache ficaram **desligados** nas medições. Os números de IDE
são um proxy via Tooling API, não um sync do Android Studio. 515 módulos minúsculos não são um app
real. Veja `docs/limitations.md` para a lista completa.

## Estrutura

```
build-logic/            o plugin de settings, os plugins de módulo e seus testes de unidade
graph/graph.tsv         fonte única de verdade do grafo de projetos
tools/generate_graph.py gerador determinístico (--check reproduz byte a byte)
features/, platform/    os 514 módulos multiplataforma gerados
android-app/            aplicação Android de exemplo, autônoma
tooling/                sonda da Tooling API (proxy de sync de IDE)
verification/consumer/  consumidor externo usado para verificar os artefatos publicados
benchmarks/             aparato, CSVs brutos por execução e resumos
scripts/                verificações de poison, publicação, Android, matriz de versões e proxy de IDE
docs/                   pesquisa + fontes, design, benchmarks, versões, Android, limitações,
                        guia de adoção em produção
```

## Licença

MIT, Copyright (c) 2026 Luisa Martins. Veja `LICENSE`.
