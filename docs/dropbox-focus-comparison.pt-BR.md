# Dropbox Focus 0.7.0 vs o filtro nativo de settings deste repositório

[English](dropbox-focus-comparison.md) · **Português (Brasil)**

> **Escopo.** Este é um A/B pareado medido em **uma máquina, um grafo, uma versão do Gradle**, com
> `n = 5` amostras por célula. É uma comparação de dois *mecanismos* de focus nessa fixture. Não é um
> benchmark do seu build, e nada aqui autoriza extrapolar para um grafo de outro tamanho.
>
> **Este não é o benchmark principal do repositório.** O `README.md` e
> [`benchmarks.md`](benchmarks.md) comparam *focado vs completo* na árvore de 515 projetos no Gradle
> 9.8.1. Esta página compara *Dropbox Focus vs o filtro nativo* em uma fixture separada de 514
> projetos no Gradle 8.14.9. Os dois conjuntos de números respondem perguntas diferentes e não devem
> ser misturados.
>
> Documentos companheiros: [`research.md`](research.md) chega a conclusões sobre o Dropbox Focus a
> partir do **código-fonte e da documentação dele, sem nenhuma medição**; esta página é a metade
> medida. Ids de citação como `[F-COLLECT]` são resolvidos em [`sources.md`](sources.md).

Evidência bruta: [`benchmarks/results-dropbox-ab/`](../benchmarks/results-dropbox-ab/)
([o que contém e o que foi redigido](../benchmarks/results-dropbox-ab/README.md)).

---

## 1. O resultado medido

Mesma árvore de código, mesmo grafo KMP de 514 projetos, mesmos Gradle 8.14.9 / KGP 2.5.0 / JDK 21,
mesmo conjunto de focus, mesmas tasks. Medianas de 5 amostras por célula, após um aquecimento
descartado.

| fase | o que mede | Dropbox Focus 0.7.0 | filtro nativo de settings |
| --- | --- | --- | --- |
| (a) criar ou trocar uma seleção | a etapa de geração | **9122 ms** | **não existe etapa de geração** |
| (a) primeira invocação de task após selecionar | custo da seleção, não de compilação | 778 ms | 861 ms |
| (a) ponta a ponta | geração + primeira invocação | **9849 ms** | **861 ms** |
| (b) `--dry-run` repetido | configuração + grafo de tasks | 714 ms | 723 ms |
| (b) build repetido sem nada a fazer | mesmas tasks, nada a fazer | 758 ms | 752 ms |
| (c) compilação a frio + teste do fecho | trabalho idêntico | 2911 ms | 2938 ms |
| (c) publicação Maven offline | trabalho idêntico | 756 ms | 868 ms |
| (c) controle sem focus, sem seleção | todos os 514 projetos configurados | 9035 ms | 9190 ms |

Leia como duas afirmações separadas.

**1. Estas medições não mostram diferença relevante em builds repetidos.** Uma vez que a seleção do
Dropbox existe, os dois mecanismos colocam os mesmos 5 projetos no build e o Gradle executa a mesma
lista de tasks. Todo cenário repetido fica dentro de algumas dezenas de milissegundos, dentro da
dispersão entre execuções desta fixture. Isso é uma afirmação sobre o que estas amostras mediram,
não uma alegação de que os dois mecanismos são equivalentes em geral: 5 amostras em um grafo não
resolvem diferenças abaixo de cerca de 100 ms, e nada dizem sobre grafos, hosts ou cargas que não
foram executados.

**2. Selecionar e reselecionar é onde os dois diferem, e a diferença é grande.** O Dropbox Focus
precisa rodar um build do Gradle que configura os 514 projetos e percorre as configurations de cada
projeto para escrever o arquivo de settings dele `[F-COLLECT]`: 9122 ms a cada vez que o conjunto de
focus muda. O filtro nativo não tem etapa de geração; a seleção é a leitura de uma propriedade do
Gradle no momento do settings, então trocar o focus custa um build ao preço do build focado (861 ms
ponta a ponta aqui) em vez de uma geração sobre o grafo inteiro mais esse build.

A consequência prática é sobre **com que frequência o conjunto de focus muda**. Quem foca uma vez
por semana paga 9122 ms uma vez por semana e depois vê tempos de build que este experimento não
consegue separar. Uma pessoa, um script ou um job de CI que muda a seleção a cada invocação paga
esse custo toda vez: 9849 ms contra 861 ms nesta fixture. Se essa razão se mantém em um grafo maior
**não foi medido**, e não é alegado aqui, ainda que a etapa de geração ser uma configuração do grafo
inteiro (veja o controle sem focus abaixo) seja uma razão estrutural para esperar que ela acompanhe o
tamanho do grafo.

Um ponto medido a favor do plugin no lado dos builds repetidos: o braço nativo relê o
`graph/graph.tsv` (514 linhas) a cada invocação e, no `--dry-run`, os braços ficam a 9 ms de
distância (714 ms vs 723 ms), o que está dentro do ruído desta fixture.

### Por que o controle sem focus importa

Configurar os 514 projetos sem nenhuma seleção custa 9035 ms (braço dropbox) e 9190 ms (braço
nativo). A etapa de geração do Dropbox custa 9122 ms. É isso que torna o número de (a)
interpretável: nesta fixture a etapa de geração **é** uma configuração do grafo inteiro mais uma
escrita barata, que é exatamente o que o `CreateFocusSettingsTask.collectDependencies()` faz por
construção `[F-COLLECT]`. O controle também mostra que os dois braços pagam o mesmo preço quando nada
está focado, que é justamente o custo que os dois mecanismos existem para evitar.

---

## 2. Gradle 9: uma checagem separada de passa/falha, não uma comparação de tempo

Executado no Gradle 9.8.1, a versão que o wrapper deste repositório fixa. Evidência:
[`gradle9-compat.csv`](../benchmarks/results-dropbox-ab/gradle9-compat.csv). São invocações únicas de
passa/falha; nenhum tempo no Gradle 9 foi coletado em nenhum dos braços.

| braço | comando | resultado | detalhe |
| --- | --- | --- | --- |
| dropbox | `:feature-100-test:focus` | **falha** | `'org.gradle.api.Project org.gradle.api.artifacts.ProjectDependency.getDependencyProject()'` |
| dropbox | `:feature-100-test:jvmTest`, usando uma seleção **gerada no Gradle 8.14.9** | passa | `BUILD SUCCESSFUL`, 5 projetos do fecho tocados |
| nativo | `-Pfocus=:feature-100-test :feature-100-test:jvmTest` | passa | `focus: mode=focused source=-Pfocus selectors=:feature-100-test requested=1 included=5 graph=514` |

O Focus 0.7.0 não consegue *gerar* uma seleção no Gradle 9 aqui: o `collectDependencies()` chama
`ProjectDependency.getDependencyProject()`, removido no Gradle 9.0 `[F-COLLECT]` `[G-DEPPROJ]`. Isso
reproduz o relato upstream `[F-ISSUE54]`, que segue aberto, assim como a correção proposta
`[F-PR55]`.

Um arquivo de settings gerado antes ainda *funciona* no Gradle 9, porque esse arquivo gerado é
Groovy comum com `include` + `projectDir` em um laço sobre um CSV `[F-GEN]`. Então, nesta fixture, a
etapa de seleção está morta no Gradle 9 enquanto um build a partir de uma seleção já gerada continua
rodando. No Gradle 8.14.9 a mesma task de geração tem sucesso e o Gradle imprime que recursos
deprecados foram usados, tornando o build incompatível com o Gradle 9.0.

---

## 3. O que foi mantido idêntico

Os dois braços são dois clones da **mesma** árvore de fixture. Um diff recursivo entre eles reporta
diferenças exatamente na ligação do settings e em mais nada.

| mantido idêntico | valor |
| --- | --- |
| origem | este repositório @ `90bbd5cfafa76c71430b0636d4ca10fec32e796d` |
| grafo de projetos | 514 projetos, `tools/generate_graph.py --features 128 --android-features 0 --seed 20261216` |
| build logic | o próprio build incluído `build-logic` deste repositório, byte a byte igual nos dois braços |
| Gradle | 8.14.9, SHA-256 conferido contra `gradle/distributions.sha256` |
| Kotlin | KGP 2.5.0, KMP com targets JVM + JS(node) |
| AGP no classpath do build-logic | 8.13.2 (`focus.agpVersion`); nenhum target Android é aplicado |
| JDK | OpenJDK 21, toolchain Kotlin JVM 21 |
| `gradle.properties` | arquivo idêntico: `-Xmx6g`, `parallel=true`, `workers.max=4`, `caching=false`, `configuration-cache=false`, `daemon=true` |
| `GRADLE_USER_HOME` | local ao experimento, compartilhado pelos dois braços, sem init scripts globais |
| conjunto de focus | fecho para frente de `:feature-100-test` = 5 projetos |
| tasks | `:feature-100-test:jvmTest :feature-100-test:jsNodeTest`; cenário de publicação `:feature-100-api:publishAllPublicationsToLocalStagingRepository` |

| difere, por desenho | braço dropbox | braço nativo |
| --- | --- | --- |
| `settings.gradle.kts` | `plugins { id("com.dropbox.focus") version "0.7.0" }` | `plugins { id("dev.luisamartins.focus.settings") }` |
| lista de includes | `settings-all.gradle` estático, 514 pares `include` + `projectDir` | derivada de `graph/graph.tsv` no momento do settings |
| como a seleção é expressa | arquivo marcador `.focus` escrito por `:<módulo>:focus` | `-Pfocus=:<módulo>` |

### O comparador é o artefato publicado, sem modificação

`com.dropbox.focus:focus:**0.7.0**`, sha256 do jar
`d8e9e362ee5f39946b9fc1b500e6ea211f79df94f64df3ddfc6f7994307c094f`, resolvido do Maven Central pelo
marcador de plugin `com.dropbox.focus:com.dropbox.focus.gradle.plugin:0.7.0`, que é a versão mais
alta publicada para as duas coordenadas `[F-MAVEN]`. Fonte: <https://github.com/dropbox/focus> na tag
[`0.7.0`](https://github.com/dropbox/focus/tree/0.7.0) = commit `67f0393` `[F-TAG]`. Nada nele foi
alterado. O código-fonte dele foi lido nessa tag para desenhar a cola da fixture e para explicar as
falhas descritas abaixo; a `main` upstream não foi usada `[F-HEAD]`.

### Por que o conjunto de focus é o fecho de um único projeto

A task `focus` do Dropbox é registrada por subprojeto e recebe exatamente um projeto, então a única
seleção que ela consegue expressar é o fecho para frente de um projeto `[F-PLUGIN]`.
`:feature-100-test` foi escolhido porque o fecho dele (`:feature-100-test`, `:feature-100-impl`,
`:feature-100-api`, `:platform`, `:platform-core`) é um conjunto de 5 projetos que ainda exercita
compilação KMP real, dois targets e uma task de teste real. O filtro nativo recebeu o mesmo seletor
único.

### Cobertura, dita sem rodeio

* 514 dos 515 projetos deste repositório. O que ficou de fora é o `:android-app`, e as duas features
  com target Android foram regeradas como JVM+JS. **Por quê:** a etapa de geração do Dropbox
  configura o grafo inteiro, então um target Android teria arrastado o AGP e um SDK do Android para
  dentro da medição mais importante de todas, e para um canto de versões em que o AGP 8.13.2 e o AGP
  exigido pelo Gradle 9 não se sobrepõem. O comportamento de focus em Android, portanto, **não está
  coberto**.
* Gradle 8.14.9 apenas para os tempos, porque é o Gradle mais novo que os dois braços conseguem
  rodar. O Gradle 9 aparece só como a tabela de passa/falha da §2.
* 5 amostras medidas por célula, após um aquecimento descartado. Suficiente para separar um efeito de
  9 s de um de 0,01 s; insuficiente para resolver diferenças abaixo de cerca de 100 ms.
* Uma máquina, um grafo, uma carga de trabalho. Nenhum fator de escala é derivável disto.

---

## 4. Método e controles

* **Arnês:** cada invocação cronometrada é um subprocesso ao redor do launcher do Gradle; o tempo de
  parede vem de um relógio monotônico ao redor dessa chamada, então inclui a partida do cliente JVM,
  o repasse para o daemon e a saída.
* **Offline:** toda execução cronometrada passa `--offline`. As dependências, as distribuições do
  node e do yarn do Kotlin/JS e o próprio plugin Focus foram baixados online uma vez antes.
* **Sem build scan, sem cache remoto, sem configuration cache, sem init scripts globais.**
  `org.gradle.caching=false`, `org.gradle.configuration-cache=false`, `GRADLE_USER_HOME` local ao
  experimento. O configuration cache fica desligado nos dois braços de qualquer forma, porque o
  `CreateFocusSettingsTask` se declara incompatível com ele `[F-CC]`; isso também coincide com a
  configuração usada pelos benchmarks do próprio repositório.
* **Daemon quente** em todos os cenários; o daemon nunca é parado no meio de um cenário.
* **Ordem alternada:** a ordem do par se inverte nas execuções ímpares.
* **Execução de acomodação:** uma invocação idêntica, não cronometrada, do mesmo braço imediatamente
  antes de cada invocação cronometrada. Isso foi adicionado depois que uma primeira tentativa mostrou
  um artefato limpo de cerca de 650 ms: um único daemon atende os dois diretórios de fixture, e o
  primeiro build depois que o daemon troca de diretório de projeto é consistentemente mais lento. Sem
  a execução de acomodação, cada número dependia de qual braço havia rodado antes dele. A execução de
  acomodação é trabalho idêntico nos dois braços.
* **O que é reiniciado, por cenário**, dito porque "a frio" não significa nada sem isso:

  | cenário | reiniciado antes de cada execução |
  | --- | --- |
  | select | apenas o estado de seleção do braço: dropbox `.focus` + `build/focus.settings.gradle` + `build/moduleToDirMap.csv`; nativo `local.focus.properties`. As saídas de build são **mantidas** de propósito, para que o segmento meça a seleção e não a recompilação. |
  | dryrun / noop | nada |
  | cold | o `build/` dos 5 projetos do fecho, nos dois braços |
  | publish | um repositório de arquivos novo e vazio por execução |
  | full | o marcador `.focus` do dropbox é removido para que o `settings-all.gradle` se aplique; o nativo não recebe `-Pfocus` |

  O cache de dependências e o daemon nunca são reiniciados, então nenhum braço é cronometrado
  enquanto provisiona dependências.
* **Estatística:** mediana, mínimo, máximo e desvio absoluto mediano (MAD) sobre as execuções bem
  sucedidas de cada célula. Medianas porque uma execução de publicação do braço nativo levou 8045 ms
  contra um mínimo de 746 ms, quase certamente carga externa em uma máquina compartilhada. Essa
  execução foi **mantida** no `runs.csv` em vez de apagada, e é por isso que o MAD de publicação do
  nativo (122 ms) é mais largo que o do dropbox (39 ms).

### A única adaptação, e por que foi necessária

O Dropbox Focus escreve o `focus.settings.gradle` e o `moduleToDirMap.csv` **dentro de
`<módulo>/build/`** `[F-OUT]`. Apagar esse diretório, que é o que qualquer "build a frio" significa,
destrói o arquivo para o qual o marcador `.focus` aponta, e o build seguinte morre antes mesmo de o
settings ser avaliado:

```
* What went wrong:
Could not read script '.../features/feature-100/test/build/focus.settings.gradle' as it does not exist.
```

Essa é a issue upstream #23, aberta até hoje `[F-ISSUE23]`, reproduzida aqui. Sem uma adaptação, o
braço do Dropbox simplesmente não tem cenário a frio.

A adaptação: os dois arquivos gerados são movidos para o lado e restaurados em volta do apagamento.
Eles são estado de seleção, não saída de compilação, e tirá-los de dentro de `build/` é a contorna
que a própria pessoa que reportou a issue sugere `[F-ISSUE23]`. **O plugin não é modificado.** Tanto
a falha crua quanto os tempos adaptados foram registrados.

Nenhuma outra adaptação foi necessária. Em particular, a travessia do Focus (`evaluationDependsOn` em
cada projeto e depois os `ProjectDependency`s de cada configuration) funcionou contra as
configurations geradas pelo KMP sem tratamento especial no Gradle 8.14.9: encontrou exatamente o
conjunto certo.

---

## 5. Paridade: os dois braços realmente fizeram a mesma coisa

Quatro portões. Cada portão prova uma coisa diferente, sobre um número diferente de amostras, então
eles não são intercambiáveis.

**Projetos selecionados**, nas 5 execuções, nos dois braços.
[`selection-parity.json`](../benchmarks/results-dropbox-ab/selection-parity.json): os dois braços
incluem exatamente `:feature-100-api`, `:feature-100-impl`, `:feature-100-test`, `:platform`,
`:platform-core`. `same_selection=true`; `matches_graph_closure=true` (igual ao fecho calculado de
forma independente a partir do `graph/graph.tsv`); `dropbox_generated_set_matches=true` (o próprio
`moduleToDirMap.csv` do Focus lista os mesmos 5). A linha de log do braço nativo confirma a escala:
`included=5 graph=514`.

**Grafo de tasks**, apenas na **execução 1 de cada cenário**, recalculado a partir dos logs
retidos. [`task-parity.txt`](../benchmarks/results-dropbox-ab/task-parity.txt): listas `> Task ...`
ordenadas idênticas em todos os cenários, select 95/95, dryrun 7/7, noop 95/95, cold 95/95, publish
86/86, controle sem focus 2131/2131. O que cobre **as 5 execuções** é mais fraco, mas ainda é por
execução: as contagens de tasks executadas e up-to-date no `runs.csv` batem célula a célula nos dois
braços (cold: 45 executadas, 23 up-to-date; controle sem focus: 6 executadas, 2098 up-to-date). Ou
seja, "lista de tasks idêntica" está provado para a execução 1 e "contagens de tasks idênticas" para
as 5.

**Resultados de teste**, nas 5 execuções a frio, nos dois braços.
[`test-output-parity.txt`](../benchmarks/results-dropbox-ab/test-output-parity.txt): o sha256 sobre o
XML do JUnit do módulo focado, com os timestamps normalizados, dá o mesmo digest
`d4730c9660e686674c45f7d8cfded76173885f7ed7ef031d3336eaede2700706` nas dez execuções. Os braços
produziram os mesmos testes passando, não apenas o mesmo tempo de parede.

**Artefatos publicados**, nas 5 execuções de publicação, nos dois braços, mais uma comparação arquivo
a arquivo da execução 5.
[`publish-output-parity.txt`](../benchmarks/results-dropbox-ab/publish-output-parity.txt): 80
arquivos por execução nos dois braços, estáveis byte a byte nas cinco execuções **dentro** de cada
braço, com um digest diferente **entre** os braços. Essa diferença foi perseguida em vez de ignorada
([`publish-parity-detail.txt`](../benchmarks/results-dropbox-ab/publish-parity-detail.txt), execução
5):

* 55 arquivos idênticos byte a byte;
* 15 são `maven-metadata*` e os checksums dele, que embutem um timestamp `lastUpdated` de relógio;
* os 10 restantes descendem todos de um arquivo, `feature-100-api-js-0.1.0.klib`. Ao desempacotá-lo,
  só `default/ir/strings.knt` e `default/manifest` diferem, e o `strings.knt` devolve uma lista de
  strings idêntica depois que o caminho da fixture de cada braço é normalizado: o Kotlin/JS embute o
  **caminho absoluto do arquivo-fonte** na tabela de strings da IR, o que desloca os prefixos de
  comprimento, o que muda `serializedIrFileFingerprints` / `serializedKlibFingerprint` no manifest, o
  que muda os checksums do klib, o que muda os metadados `.module` que registram esses checksums;
* 0 sem explicação.

Então a comparação de publicação é um empate genuíno sobre trabalho idêntico, e a diferença de bytes
é um artefato de os dois clones viverem em caminhos absolutos diferentes, não do focus. Repare na
assimetria em relação ao portão de testes: saída idêntica byte a byte entre os dois braços está
provada para o **XML do JUnit em todas as execuções**, enquanto para o repositório Maven publicado o
que está provado é a estabilidade de bytes dentro de cada braço mais uma diferença entre eles
totalmente classificada e derivada de caminho.

---

## 6. Comportamento do plugin, a partir do código dele e destas execuções

Não são alegações de tempo; é o que o artefato publicado faz.

* O `FocusPlugin` se pendura em `settingsEvaluated` e aplica ou o arquivo de settings gerado por
  módulo (quando o `.focus` existe e nenhuma task `focus`/`clearFocus` está na linha de comando) ou o
  arquivo estático com todos os projetos `[F-PLUGIN]`. O marcador é detectado por existência de
  arquivo, e a checagem de nome de task compara o último segmento de caminho de cada task pedida
  contra um conjunto fixo.
* O `CreateFocusSettingsTask.collectDependencies()` chama `evaluationDependsOn` em cada projeto
  alcançado e depois lê os `ProjectDependency`s de **todas** as configurations `[F-COLLECT]`. É por
  isso que a etapa de geração custa uma configuração do grafo inteiro, e é a linha que quebra no
  Gradle 9.
* O arquivo de settings gerado fixa o caminho **absoluto** do `moduleToDirMap.csv` `[F-GEN]`, então
  os artefatos gerados não são realocáveis entre checkouts, e não sobrevivem a um `clean` `[F-OUT]`
  `[F-ISSUE23]`.
* O `notCompatibleWithConfigurationCache(...)` está declarado na task de geração `[F-CC]`, então um
  projeto que usa configuration cache não consegue gerar um arquivo de focus com o cache ligado.
* No Gradle 8.14.9 a execução de geração imprime o aviso de incompatibilidade com o Gradle 9.

---

## 7. O que não foi executado

* **Tooling API / requisição de modelo pela IDE.** Não medido, em nenhum dos braços. A sonda do
  próprio repositório constrói um `GradleConnector` sem fixar uma instalação nem um Gradle user home,
  então teria usado a versão do wrapper de cada fixture e o Gradle home global, no qual este
  experimento não tinha permissão de mexer. O cenário `--dry-run` é o proxy mais próximo presente
  aqui, isolando o tempo de configuração mais grafo de tasks, e ali os braços ficam a 9 ms de
  distância. **Nenhum sync do Android Studio ou do IntelliJ foi medido.**
* **Android.** O `:android-app` e as duas features com target Android foram regerados como JVM+JS.
* **Tempos no Gradle 9.** Impossível para a etapa de seleção do braço dropbox; registrado apenas como
  passa/falha.
* **A `main` upstream do Focus.** Não usada; apenas o artefato 0.7.0 publicado.
* **Conjuntos de focus com vários seletores.** O Dropbox Focus seleciona um projeto por vez, então
  uma comparação com vários seletores não tem braço dropbox para rodar. O filtro nativo aceita vários
  seletores; esse caminho **não** faz parte desta comparação.
* **Uma segunda máquina, um segundo tamanho de grafo ou um segundo conjunto de focus.** Nenhum. Cada
  número aqui é um host, um grafo de 514 projetos e um fecho de 5 projetos.
* **Configuration cache e build cache.** Desligados nos dois braços.

Nada neste relatório é estimado. Cada número vem do
[`runs.csv`](../benchmarks/results-dropbox-ab/runs.csv) ou do
[`gradle9-compat.csv`](../benchmarks/results-dropbox-ab/gradle9-compat.csv).

---

## 8. Tabelas completas de resultado

Cada célula abaixo é uma linha do
[`summary.csv`](../benchmarks/results-dropbox-ab/summary.csv), reproduzível a partir do `runs.csv`
com o trecho de código que está no
[README da evidência](../benchmarks/results-dropbox-ab/README.md#recompute-the-published-numbers-from-runscsv).

### (a) primeira seleção ou troca

| segmento | braço | n | mediana | mín | máx | MAD | tasks executadas | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| generate | dropbox | 5 | **9122 ms** | 7920 ms | 9751 ms | 629 ms | 2 | 5 |
| generate *(não existe etapa de geração)* | nativo | 5 | **0 ms** | 0 ms | 0 ms | 0 ms | 0 | 0 |
| first-invocation | dropbox | 5 | **778 ms** | 727 ms | 874 ms | 25 ms | 6 | 62 |
| first-invocation | nativo | 5 | **861 ms** | 795 ms | 875 ms | 14 ms | 6 | 62 |
| end-to-end | dropbox | 5 | **9849 ms** | 8698 ms | 10625 ms | 776 ms | 8 | 67 |
| end-to-end | nativo | 5 | **861 ms** | 795 ms | 875 ms | 14 ms | 6 | 62 |

A linha `generate` do nativo é um zero literal, não uma medição: não há nada a gerar, então não havia
comando a cronometrar. Essas cinco linhas carregam `status=NOT-APPLICABLE` no `runs.csv`. Os 83 ms
pelos quais o braço nativo perde o `first-invocation` **não** são uma penalidade por invocação: nesse
cenário o braço dropbox tinha acabado de rodar a task `focus` dele contra o mesmo diretório de
projeto, então o daemon dele estava mais quente. A leitura mais limpa do custo por invocação é a
linha de `--dry-run` abaixo, em que a diferença é de 9 ms.

### (b) invocação repetida, `--dry-run` (só configuração + grafo de tasks)

| braço | n | mediana | mín | máx | MAD | tasks executadas |
| --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **714 ms** | 710 ms | 744 ms | 4 ms | 0 |
| nativo | 5 | **723 ms** | 703 ms | 733 ms | 7 ms | 0 |

### (b) invocação repetida, mesmas tasks, nada a fazer

| braço | n | mediana | mín | máx | MAD | tasks executadas | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **758 ms** | 732 ms | 811 ms | 16 ms | 6 | 62 |
| nativo | 5 | **752 ms** | 736 ms | 776 ms | 1 ms | 6 | 62 |

### (c) compilação a frio + teste do fecho idêntico

| braço | n | mediana | mín | máx | MAD | tasks executadas | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **2911 ms** | 2718 ms | 3145 ms | 181 ms | 45 | 23 |
| nativo | 5 | **2938 ms** | 2679 ms | 3110 ms | 172 ms | 45 | 23 |

### (c) publicação Maven offline idêntica em um repositório novo

| braço | n | mediana | mín | máx | MAD | tasks executadas | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **756 ms** | 717 ms | 972 ms | 39 ms | 14 | 54 |
| nativo | 5 | **868 ms** | 746 ms | 8045 ms | 122 ms | 14 | 54 |

O máximo de 8045 ms do nativo é um único ponto fora da curva em uma máquina compartilhada, retido
nos dados brutos. Os mínimos (717 ms vs 746 ms) são a afirmação honesta deste cenário.

### (c) controle sem focus: nenhuma seleção em nenhum dos braços

| braço | n | mediana | mín | máx | MAD | tasks executadas | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **9035 ms** | 8352 ms | 10098 ms | 655 ms | 6 | 2098 |
| nativo | 5 | **9190 ms** | 8492 ms | 9930 ms | 263 ms | 6 | 2098 |

---

## 9. Reproduzindo a fixture

Esta é a metodologia registrada junto com a execução original, reproduzida aqui para que a montagem
seja auditável. **Ela não foi reexecutada para este commit**, que apenas publica o relatório e os
arquivos de evidência; os números acima vêm do CSV registrado, não de uma execução nova.

```sh
# 0. espaço de trabalho isolado; nada aqui escreve no seu checkout principal
mkdir -p /tmp/focus-ab && cd /tmp/focus-ab
git clone --depth 1 --branch 0.7.0 https://github.com/dropbox/focus.git focus-upstream   # só o código

# 1. dois clones deste repositório, mesmo commit, mesmo grafo gerado de 514 projetos
for d in fixture-native fixture-dropbox; do
  git clone https://github.com/lomartins/gradle-kmp-focus.git "$d"
  (cd "$d" && git checkout 90bbd5cfafa76c71430b0636d4ca10fec32e796d \
     && python3 tools/generate_graph.py --features 128 --android-features 0 --seed 20261216 \
     && rm -rf android-app \
     && printf '\nfocus.kgpVersion=2.5.0\nfocus.agpVersion=8.13.2\n' >> gradle.properties)
done

# 2. Gradle 8.14.9, com checksum conferido contra a lista do próprio repositório
mkdir -p dist gradle-home && cd dist
curl -sSLO https://services.gradle.org/distributions/gradle-8.14.9-bin.zip
grep gradle-8.14.9-bin.zip ../fixture-native/gradle/distributions.sha256 | sha256sum -c -
unzip -q gradle-8.14.9-bin.zip && cd ..

# 3. a única cola de fixture: a ligação de settings do braço dropbox
#    - fixture-dropbox/settings-all.gradle: 514 pares `include` + `projectDir` transcritos
#      de graph/graph.tsv
#    - fixture-dropbox/settings.gradle.kts: plugins { id("com.dropbox.focus") version "0.7.0" }
#      com focus { allSettingsFileName.set("settings-all.gradle") }
#    fixture-native mantém o plugin de settings deste repositório, sem alteração.

# 4. baixe as dependências online uma vez; toda execução cronometrada depois é --offline
export GRADLE_USER_HOME=/tmp/focus-ab/gradle-home
export GRADLE=/tmp/focus-ab/dist/gradle-8.14.9/bin/gradle
"$GRADLE" -p fixture-dropbox --console=plain :feature-100-test:jvmTest :feature-100-test:jsNodeTest
"$GRADLE" -p fixture-native  --console=plain -Pfocus=:feature-100-test \
  :feature-100-test:jvmTest :feature-100-test:jsNodeTest

# 5. depois o A/B pareado: para cada cenário e execução, reinicie só o que a §4 lista, execute uma
#    invocação de acomodação não cronometrada do mesmo braço, e então cronometre a invocação com um
#    relógio monotônico, alternando qual braço vai primeiro nas execuções ímpares. 5 amostras
#    cronometradas por célula, após um aquecimento.
```

Uma observação sobre o host usado: o Gradle recebeu `-Xmx6g`, então um contêiner ou cgroup limitado
de memória mata o daemon por OOM no meio da execução. As execuções registradas foram lançadas fora
de um limite desses, e nenhum outro build pesado teve permissão de se sobrepor a elas.
