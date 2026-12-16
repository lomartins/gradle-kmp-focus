# Guia de adoção em produção

Como pegar o mecanismo de focus deste repositório e introduzi-lo em um monorepo Kotlin Multiplatform
grande e já existente, sem dia da virada, sem um segundo grafo de projetos e sem afirmar resultados
que você não mediu.

[English](production-adoption.md) · **Português (Brasil)**

O formato alvo assumido ao longo do texto: 500 ou mais subprojetos Gradle, features divididas em
módulos `api`, `impl`, `test` e `sample`, convention plugins já morando em um included build, e um
`settings.gradle(.kts)` que é ou uma lista longa de chamadas `include(...)`, ou um laço sobre
diretórios, ou o Dropbox Focus.

Leia [`docs/design.md`](design.md) primeiro para entender como o mecanismo funciona, e
[`docs/limitations.md`](limitations.md) para saber o que ele custa. Este guia é o caminho de
migração, não uma segunda descrição do design.

**Conteúdo**

1. [O que este guia afirma, e o que não afirma](#1-o-que-este-guia-afirma-e-o-que-não-afirma)
2. [O que a prova de conceito realmente faz](#2-o-que-a-prova-de-conceito-realmente-faz)
3. [O que a PoC não faz, e sua migração vai ter que fazer](#3-o-que-a-poc-não-faz-e-sua-migração-vai-ter-que-fazer)
4. [Fase 0: uma linha de base honesta](#4-fase-0-uma-linha-de-base-honesta)
5. [Fase 1: escolha uma única fonte de verdade](#5-fase-1-escolha-uma-única-fonte-de-verdade)
6. [Fase 2: inventariar e comparar antes de virar qualquer chave](#6-fase-2-inventariar-e-comparar-antes-de-virar-qualquer-chave)
7. [Fase 3: aplique o plugin inerte, com padrão completo](#7-fase-3-aplique-o-plugin-inerte-com-padrão-completo)
8. [Fase 4: habilite a seleção para um time](#8-fase-4-habilite-a-seleção-para-um-time)
9. [Armadilhas que mordem em um monorepo real](#9-armadilhas-que-mordem-em-um-monorepo-real)
10. [Diagnóstico](#10-diagnóstico)
11. [Publicação e paridade de consumidor](#11-publicação-e-paridade-de-consumidor)
12. [CI: sombra primeiro, gates sempre](#12-ci-sombra-primeiro-gates-sempre)
13. [Métricas que sobrevivem a uma revisão](#13-métricas-que-sobrevivem-a-uma-revisão)
14. [Promoção e rollback](#14-promoção-e-rollback)
15. [Versões: três perguntas diferentes](#15-versões-três-perguntas-diferentes)
16. [Mantenha mínimo](#16-mantenha-mínimo)
17. [Fontes](#17-fontes)

---

## 1. O que este guia afirma, e o que não afirma

**Afirma.** O mecanismo deste repositório é pequeno, usa apenas API pública e antiga de `Settings` do
Gradle, e é reproduzível: cada número do README tem um script e um log versionado. A migração abaixo
está ordenada de modo que cada fase tenha valor por si só e possa ser abandonada por si só, e de modo
que nenhuma fase mude o comportamento de quem desenvolve antes de uma medição e um diff concordarem.

**Não afirma.**

* **Nenhum ganho prometido em produção.** As medições em [`docs/benchmarks.md`](benchmarks.md) são de
  uma máquina, um grafo sintético de 515 módulos deliberadamente baratos, com build cache e
  configuration cache desligados. Não são um multiplicador para aplicar ao seu app. Os seus números
  vêm da [§13](#13-métricas-que-sobrevivem-a-uma-revisão).
* **Nenhuma afirmação sobre sync do Android Studio.** O que foi medido é uma busca de modelo pela
  Tooling API, rotulada como proxy em [`docs/benchmarks.md`](benchmarks.md). O sync ponta a ponta do
  Studio, incluindo indexação, está no roadmap aberto no [README](../README.pt-BR.md), sem medição.
* **Nenhuma afirmação sobre configuration cache ou Isolated Projects.** Os dois estavam desligados em
  todas as medições. Como o focus interage com entradas de configuration cache por seleção é algo não
  medido ([`docs/limitations.md`](limitations.md)).
* **Nenhuma afirmação sobre targets Apple.** Só JVM, Kotlin/JS (Node) e Android foram exercitados.
* **Focus não é um controle de segurança nem de autorização.** Excluir um projeto do modelo de build o
  esconde *daquela invocação*, nada mais. Não restringe acesso ao código, não impõe ownership e nunca
  deve ser citado como fronteira de isolamento entre times. As únicas propriedades próximas de
  segurança afirmadas aqui são as de cadeia de suprimentos
  ([`docs/versions.md`](versions.md), "Third-party distribution and support exception").

---

## 2. O que a prova de conceito realmente faz

### 2.1 O mecanismo inteiro

[`FocusSettingsPlugin`](../build-logic/src/main/kotlin/dev/luisamartins/focus/settings/FocusSettingsPlugin.kt)
é um `Plugin<Settings>`. Ele carrega um grafo declarado, resolve a seleção e então faz exatamente
duas coisas por projeto selecionado:

```kotlin
resolution.projects.forEach { node ->
    settings.include(node.path)
    val descriptor = settings.project(node.path)
    descriptor.projectDir = File(rootDir, node.relativeDir)
}
```

`Settings.include(String)` recebe **caminhos de projeto, não caminhos de arquivo**, infere um
diretório a partir do caminho relativo a `rootDir` e cria projetos intermediários se eles não
existirem; o diretório é então sobrescrito por `ProjectDescriptor.setProjectDir(File)`
`[G-INCLUDE]` `[G-DESC]`. Projetos que não são incluídos nunca são configurados, então o Gradle nunca
localiza, compila ou avalia os build scripts deles. Isso é provado, não inferido, por
[`scripts/poison_check.sh`](../scripts/poison_check.sh): o build script de um módulo não relacionado
recebe um `error(...)`, o build completo falha, o build focado passa, e o arquivo é restaurado e
reverificado contra o gerador.

A seleção é lida com `Settings.getProviders()` (Gradle 6.8), que é o que a mantém correta para o
configuration cache; veja [`docs/versions.md`](versions.md) para o piso de API.

### 2.2 Precedência e modos, como implementados

De [`FocusInput`](../build-logic/src/main/kotlin/dev/luisamartins/focus/graph/FocusInput.kt), o
primeiro valor não nulo entre:

| Posição | Entrada | Constante | Observação |
| --- | --- | --- | --- |
| 1 | propriedade Gradle `focus` | `FocusInput.PROPERTY` | `-Pfocus=`, **e também** `gradle.properties`, `org.gradle.project.focus`, `ORG_GRADLE_PROJECT_focus` `[G-GRADLEPROP]` |
| 2 | ambiente `GRADLE_KMP_FOCUS` | `FocusInput.ENVIRONMENT` | para jobs de CI e shells |
| 3 | `local.focus.properties`, chave `focus` | `FocusInput.LOCAL_FILE` | ignorado pelo git; a única entrada que um sync de IDE consegue fornecer |
| 4 | nada definido | | **build completo** |

Modos, com precisão:

* **padrão completo.** Nenhuma seleção em lugar nenhum significa que todos os projetos do grafo são
  incluídos, e `FocusResolution.mode` reporta `full`.
* **override completo explícito.** `-Pfocus=all` expande para todos os projetos do grafo
  (`ProjectGraph.expand`, `if (selector == "all")`). A composição é igual à do padrão, mas o modo
  reportado é `focused` e a origem é registrada, que é exatamente o que você quer ver em um log
  quando alguém fixou uma seleção no `gradle.properties` e depois a sobrescreveu de volta para tudo.
* **focado.** Qualquer outro conjunto de seletores resolve para o fecho transitivo dos projetos
  solicitados.

Formas de seletor, todas de `ProjectGraph.expand`:

| Forma | Exemplo | Resolve para |
| --- | --- | --- |
| feature | `feature-100` | todos os módulos daquela feature, restritos por `focus.scopes` se estiver definido |
| feature + kind | `feature-100:impl` | exatamente aquele módulo; **`focus.scopes` é ignorado nesta forma** |
| caminho de projeto | `:platform-core` | aquele projeto só |
| `all` | `all` | todos os projetos do grafo |

`-Pfocus.scopes=api,impl` só restringe a forma de feature pura. Essa assimetria está no código, não é
uma simplificação de documentação: quando um seletor contém `:`, o filtro de kind é substituído pelo
único kind nomeado no seletor.

Toda seleção puxa o **fecho transitivo completo para a frente** (`ProjectGraph.closure`, em largura,
ordem determinística). Focar `feature-100` no grafo entregue dá 6 de 515 projetos
(`:feature-100-api`, `-impl`, `-sample`, `-test`, `:platform`, `:platform-core`); o `focusReport`
imprime 7 porque conta o projeto raiz.

### 2.3 Superfície fail-closed

Nada degrada silenciosamente para "construir tudo" ou "não construir nada". O build falha com:
seletor desconhecido (com lista de sugestões), kind de módulo desconhecido, `feature:kind:extra`
malformado, entrada vazia em uma lista de seletores, seleção que casa com uma feature mas com nenhum
módulo do kind pedido, `focus.scopes` sem seleção, escopo desconhecido, caminhos de projeto
duplicados, dois projetos compartilhando um diretório, aresta pendente, autoaresta, ciclo de
dependência (DFS iterativo, ciclo impresso) e módulo Android dependendo de módulo que não mira
Android. 33 testes de unidade em
[`build-logic/src/test`](../build-logic/src/test/kotlin/dev/luisamartins/focus/graph/ProjectGraphTest.kt)
cobrem esses casos.

`GraphException` existe especificamente para que um arquivo de grafo quebrado seja uma falha de
build, não um fallback silencioso.

---

## 3. O que a PoC não faz, e sua migração vai ter que fazer

Esta é a parte para ler antes de estimar o trabalho. A PoC é uma árvore gerada; o seu monorepo não é.

| Preocupação | Na PoC | Na sua migração |
| --- | --- | --- |
| Autoria do grafo | `tools/generate_graph.py` escreve `graph/graph.tsv` do zero | o grafo precisa ser **derivado do seu build existente** e mantido em dia com ele ([§5](#5-fase-1-escolha-uma-única-fonte-de-verdade), [§6](#6-fase-2-inventariar-e-comparar-antes-de-virar-qualquer-chave)) |
| Build scripts de módulo | todo script é exatamente `plugins { id("dev.luisamartins.focus.kmp-module") }`, e o [`graphValidate`](../build-logic/src/main/kotlin/dev/luisamartins/focus/root/FocusRootPlugin.kt) **falha se um script declarar qualquer outra coisa** | módulos reais têm scripts reais; essa checagem específica precisa ser removida ou substituída ([§7.5](#75-graphvalidate-tem-formato-de-poc)) |
| Declaração de dependências | declarada uma vez no grafo, aplicada pelo `KmpModulePlugin` | você provavelmente mantém as declarações nos build scripts e usa o grafo só para composição; nesse caso o controle de drift é um *teste*, não uma garantia estrutural |
| Layout de projetos | caminhos planos, diretórios mapeados à mão, nenhum projeto intermediário implícito | caminhos aninhados, diretórios híbridos raiz/folha, `includeFlat`, mapeamentos customizados ([§7.2](#72-registrando-caminhos-diretórios-pais-e-mapeamentos-customizados)) |
| Requisitos que não são dependência | não existem | substituições, test fixtures, módulos de lint/baseline, módulos de app só para instalar ([§7.3](#73-requisitos-que-não-são-dependência-e-arestas-internas-diretas)) |
| Configuração entre projetos | o plugin raiz toca só a raiz; nenhum convention plugin percorre a árvore | convention plugins e scripts raiz que alcançam outros projetos são a maior fonte isolada de quebra ([§9.2](#92-configuração-entre-projetos-em-convention-plugins)) |
| Variantes | módulos KMP de variante única, sem flavours | build types, product flavours, test fixtures, `androidHostTest` / `androidDeviceTest` ([§8.4](#84-source-sets-e-variantes)) |
| Dependências reversas | não são modeladas | a seleção de módulos afetados no CI precisa delas, e o focus não as fornece ([§12.4](#124-dependências-reversas-são-outro-problema)) |
| Publicação | um repositório local de arquivos, nada enviado | coordenadas reais, repositórios de staging, ordem de release ([§11](#11-publicação-e-paridade-de-consumidor)) |
| Configuration cache / Isolated Projects | desligados | você vai querer os dois; a interação aqui não foi medida |

---

## 4. Fase 0: uma linha de base honesta

Não compare um build filtrado com um build sem ajuste nenhum. Antes de encostar no
`settings.gradle.kts`:

1. Aplique primeiro o ajuste padrão para projetos grandes: `org.gradle.parallel`,
   `org.gradle.caching`, `org.gradle.tooling.parallel`, `org.gradle.jvmargs` ajustado e o
   configuration cache `[A-LARGE]`. Se uma passada simples de ajuste já der a maior parte do ganho,
   pare por aqui; esse desfecho é mais barato que uma migração de grafo.
2. Registre a linha de base com o `gradle-profiler`, usando blocos de cenário `idea-sync` /
   `studio-sync` e `--measure-config-time` para o componente de configuração `[P-SYNC]` `[P-MEASURE]`.
3. Registre os três números pelos quais você vai ser cobrado depois, por cenário: tempo de relógio,
   duração reportada pelo próprio Gradle e **o número de projetos configurados**. O terceiro é o que
   torna honesta uma comparação futura, porque uma execução mais rápida que fez menos trabalho precisa
   ficar visível como tal.
4. Escreva a linha de base no repositório, não em uma planilha que ninguém acha.

O `--configure-on-demand` do próprio Gradle merece uma medição na mesma passada: é incubadora, sempre
configura o projeto raiz e puxa os projetos alcançados por dependências de projeto e por dependências
de caminho de task `[G-COD]`. Se ele já basta para o seu build, você evitou toda esta migração.

---

## 5. Fase 1: escolha uma única fonte de verdade

### 5.1 Dois grafos permanentes é o modo de falhar

O mecanismo precisa, no momento de settings, de um mapeamento de caminho de projeto para diretório
mais informação de dependência suficiente para calcular um fecho para a frente. Só existem três
lugares honestos onde isso pode morar, e **exatamente um deles pode ser permanente**:

| Opção | Fonte de verdade | O que custa | Quando escolher |
| --- | --- | --- | --- |
| **A. Derivar** | seu `settings.gradle.kts` e os build scripts continuam sendo a autoridade; um gerador escreve o arquivo de grafo como artefato de build, regerado e verificado no CI | um gerador mais um gate de drift; o grafo nunca é editado à mão | a escolha padrão para um monorepo grande já existente |
| **B. Declarar** | o arquivo de grafo é a autoridade para *composição e diretórios*; as dependências continuam nos build scripts | o grafo vira superfície de revisão; o drift entre arestas do grafo e dependências reais precisa de teste | quando o `settings.gradle.kts` já é gerado ou baseado em laço |
| **C. Unificar** | o grafo é a autoridade para composição *e* para declaração de dependências, como nesta PoC | o mais invasivo; todo script de módulo precisa ser reescrito para tirar as dependências do grafo | greenfield, ou monorepo que já gera seus build scripts |

Escolha uma e registre a decisão. O antipadrão a evitar é manter um `settings.gradle.kts` mantido à
mão *e* um arquivo de grafo mantido à mão: dois grafos permanentes divergem, e a divergência aparece
como "meu módulo sumiu" na máquina de outra pessoa.

Repare que a PoC adota a opção C, e é por isso que o `graphValidate` dela é tão rígido. Se você
adotar A ou B, você herda o plugin de settings e a lógica de resolução, não as premissas daquela task
de validação.

### 5.2 O mínimo que o grafo precisa carregar

Para composição apenas (opções A e B), cada registro precisa de:

* o caminho de projeto Gradle, exatamente como o `include` o receberia;
* o diretório do projeto, relativo à raiz;
* as arestas para a frente, apontando para outros projetos do build.

Todo o resto em [`graph/graph.tsv`](../graph/graph.tsv) (kind, plataformas, grupo de feature) existe
para servir a gramática de seletores da PoC e o plugin de módulo dela. Mantenha o que os seus
seletores precisam e descarte o resto. TSV não é obrigatório; um formato de arquivo é. Veja a
[§16](#16-mantenha-mínimo).

### 5.3 Migrando especificamente do Dropbox Focus

Se hoje você usa o `com.dropbox.focus`, três fatos mecânicos decidem o formato da migração, todos
apurados no código fonte dele em [`docs/research.md`](research.md) §2:

* **O grafo dele é derivado pagando o preço cheio.** `CreateFocusSettingsTask.collectDependencies()`
  chama `evaluationDependsOn(project.path)` por nó e varre **todas** as configurations de todo projeto
  alcançável `[F-COLLECT]`. Qualquer invocação cujos nomes de task terminem em `focus`,
  `createFocusSettings` ou `clearFocus` carrega deliberadamente o arquivo de settings completo
  `[F-PLUGIN]`. Ou seja: focar custa uma configuração completa, e só as invocações seguintes são
  baratas.
* **O estado dele mora em `build/`.** O arquivo de settings gerado cai por padrão no diretório de
  build do módulo, então um `clean` ou um Rebuild apaga o arquivo para o qual o marcador `.focus`
  aponta `[F-OUT]` `[F-ISSUE23]`. O seu substituto precisa manter o estado de seleção fora de qualquer
  diretório de saída de task.
* **Ele está no Gradle 8.** Ele chama `ProjectDependency.getDependencyProject()`, removido no Gradle
  9.0.0 `[F-COLLECT]` `[G-DEPPROJ]` `[G-PD]`; a issue de acompanhamento e o PR de correção estão
  abertos desde 2025-09-05 `[F-ISSUE54]` `[F-PR55]`.

Consequência prática para a migração: a saída de task do próprio Focus é uma **semente** legítima para
o seu grafo (ele já conhece o fecho), mas uma péssima **fonte de verdade** (é derivada, mora em
`build/` e no Gradle 9 não roda). Gere o grafo uma vez a partir dela ou do seu arquivo de settings,
depois mova a autoridade para a opção A ou B e apague o plugin na mesma mudança que para de ler o
`.focus`.

Como o Focus varre todas as configurations sem filtrar, os fechos dele costumam ser muito maiores que
um fecho de compilação; um relato público coloca o melhor caso em cerca de 200 projetos e os casos
típicos em 600 ou mais `[T-JB]`. Espere que seus primeiros fechos derivados sejam menores, e trate
essa diferença como algo a explicar na
[§6](#6-fase-2-inventariar-e-comparar-antes-de-virar-qualquer-chave), não como ganho de graça.

---

## 6. Fase 2: inventariar e comparar antes de virar qualquer chave

Esta fase não muda nada que quem desenvolve veja. A única saída dela é um diff e uma decisão.

### 6.1 Capture a composição completa e as arestas atuais

A partir do build sem modificação, sem nenhum focus aplicado:

```bash
# equivalente ilustrativo de produção; os nomes vão diferir no seu build
./gradlew -q projects --all > /tmp/baseline-projects.txt
./gradlew -q :module:dependencies --configuration compileClasspath > /tmp/baseline-edges.txt
```

Duas ressalvas que importam mais que os comandos exatos:

* **Arestas declaradas e arestas resolvidas não são o mesmo grafo.** A própria nota de depreciação do
  Gradle para a API em que o Focus se apoia diz com todas as letras que "inspecionar apenas as
  `ProjectDependency`s declaradas pode deixar passar dependências de projeto transitivas ou
  substituídas", e aponta o `ResolutionResult` completo como a forma de descobrir o conjunto real
  `[G-DEPPROJ]`. Uma resolução é cara demais para um filtro em tempo de settings, então a posição
  honesta é: o seu grafo é um grafo de *declaração*, e os gates de paridade da
  [§12.3](#123-o-conjunto-de-gates) são o que pega a diferença.
* **Varra as configurations com que você realmente se importa.** O Focus varre todas, e é assim que
  test fixtures arrastam o mundo junto `[F-COLLECT]`. Decida explicitamente quais configurations
  contribuem arestas e registre a decisão ao lado do grafo.

### 6.2 Produza o grafo candidato e faça o diff dos dois lados

Compare duas coisas, separadamente, e exija as duas no gate:

1. **Composição.** O conjunto de caminhos de projeto no grafo candidato precisa ser igual ao conjunto
   vindo de `projects --all`, sem acréscimos e sem omissões. Compare os diretórios também; um projeto
   com `projectDir` errado vai configurar e depois falhar de um jeito que não aponta nem de longe para
   o grafo.
2. **Arestas.** Para cada projeto, o conjunto de arestas candidato contra as dependências de projeto
   declaradas. Classifique cada diferença antes de seguir:
   * *aresta faltando* (dependência real ausente do grafo): produz um fecho pequeno demais e uma falha
     de "project not found" ou de referência não resolvida sob focus. Precisa ser zero.
   * *aresta sobrando* (aresta no grafo sem dependência real): só desperdiça configuração. Tolerável
     em pouca quantidade; registre, porque é por ali que os ganhos medidos somem em silêncio.
   * *aresta substituída ou dinâmica*: não aparece nas declarações `[G-DEPPROJ]`. Modele
     explicitamente ([§7.3](#73-requisitos-que-não-são-dependência-e-arestas-internas-diretas)).

Um diff real deste repositório, para uma feature, usando os registros de grafo de verdade:

```
:feature-100-api     features/feature-100/api     api     jvm,js  feature-100  api@:platform
:feature-100-impl    features/feature-100/impl    impl    jvm,js  feature-100  api@:feature-100-api
:feature-100-sample  features/feature-100/sample  sample  jvm,js  feature-100  implementation@:feature-100-impl
:feature-100-test    features/feature-100/test    test    jvm,js  feature-100  testImplementation@:feature-100-api,testImplementation@:feature-100-impl
:platform            platform                     platform jvm,js,android platform api@:platform-core
:platform-core       platform/core                platform jvm,js,android platform
```

Lendo como quem revisa leria: o `impl` depende do próprio `api` com escopo `api`, o `api` da feature
depende do hub `:platform`, e o hub reexporta `:platform-core` por uma aresta `api`. Logo o fecho de
`feature-100` é de 6 projetos, e o único jeito de chegar a um sétimo é adicionar uma aresta. O
`feature-007-impl` mostra o caso entre features: `implementation@:feature-002-api` e
`implementation@:feature-005-api`, então focar `feature-007` puxa os módulos `api` de duas outras
features e nada do `impl` delas. Se o seu diff de produção não puder ser lido desse jeito em um pull
request, o grafo está esperto demais.

### 6.3 Coloque o diff no gate, e pare

A Fase 2 termina com um job de CI que regera o grafo candidato e falha em qualquer diferença de
composição ou qualquer aresta faltando. Nada mais muda ainda. Se esse job ficar vermelho por uma
semana, o grafo não está pronto e nenhuma pessoa desenvolvedora foi afetada.

---

## 7. Fase 3: aplique o plugin inerte, com padrão completo

### 7.1 Onde o plugin entra

Aplique o plugin de settings a partir de um included build, do mesmo jeito que este repositório faz
([`settings.gradle.kts`](../settings.gradle.kts)):

```kotlin
pluginManagement {
    includeBuild("build-logic")
    repositories { gradlePluginPortal(); mavenCentral(); google() }
}

plugins {
    id("dev.luisamartins.focus.settings")
}
```

Mantenha **um** `settings.gradle(.kts)` no local padrão. Existe correspondência um para um entre uma
instância de `Settings` e o arquivo de settings `[G-SETTINGS-ONE]`, e as saídas de emergência
acabaram: `-c` / `--settings-file` e `-b` / `--build-file` foram depreciados no Gradle 7 junto com
`StartParameter.setSettingsFile` `[G-NOC]` `[G-NOC8]`. A própria nota de depreciação do Gradle
recomenda lógica condicional dirigida por propriedade no settings exatamente para esse caso de uso
parecido com profiles do Maven `[G-NOC]`, que é o que uma propriedade de seleção é.

Sem nenhuma seleção definida em lugar nenhum, o plugin inclui o grafo inteiro. Esse é o estado
inerte: o build se comporta como antes, mas toda invocação agora registra em log o modo, a origem, a
lista de seletores e as contagens de projeto, que é o seu primeiro diagnóstico de verdade.

### 7.2 Registrando caminhos, diretórios, pais e mapeamentos customizados

Três coisas dão errado aqui em repositórios reais.

**Caminhos aninhados materializam os pais.** `include(":a:b")` cria `:a` se ele não existir
`[G-INCLUDE]`. Um pai criado implicitamente tem diretório derivado do caminho e nenhum build script,
o que em geral é inofensivo e de vez em quando não é: ele aparece em `allprojects`, está no modelo da
Tooling API e muda a sua contagem de projetos configurados. Duas saídas, ambas legítimas:

* manter os caminhos de produção como estão, aceitar os pais implícitos e contá-los nas suas métricas;
* achatar os caminhos e mapear os diretórios explicitamente, como a PoC faz (`:feature-100-api`
  morando em `features/feature-100/api`), de modo que a contagem de projetos incluídos seja igual aos
  registros do grafo mais a raiz ([`docs/design.md`](design.md), "Hybrid root/leaf directories").

**Diretórios híbridos raiz/folha.** O `platform/` deste repositório é ao mesmo tempo um projeto e o
diretório pai de `platform/core`. Isso funciona porque cada registro carrega o próprio diretório e o
plugin o define explicitamente. Se você tiver o mesmo formato, garanta que o registro do pai apareça
no grafo em vez de ser materializado implicitamente; caso contrário, selecionar só o filho dá a você,
em silêncio, um projeto pai que ninguém declarou.

**Mapeamentos customizados.** Todo projeto cujo diretório não decorre do caminho precisa do próprio
registro; não há inferência em que confiar. `Settings.includeFlat` existe para layouts não
hierárquicos, se você preferir `[G-FLAT]`, mas misturar `includeFlat` com atribuição explícita de
`projectDir` em um mesmo build é mais difícil de revisar que um mapeamento uniforme só.

Valide tudo isso mecanicamente, não lendo: o `graphValidate` da PoC falha quando o diretório de um
registro não existe e quando dois registros compartilham um diretório.

### 7.3 Requisitos que não são dependência e arestas internas diretas

Alguns projetos precisam estar no build mesmo que nenhuma dependência de projeto aponte para eles.
Casos comuns:

* um módulo puxado por `dependencySubstitution` ou por substituição de composite build, que nunca
  aparece como `ProjectDependency` declarada `[G-DEPPROJ]`;
* test fixtures ou utilitários de teste compartilhados consumidos por uma configuration que a sua
  varredura excluiu;
* módulos de lint, baseline ou codegen referenciados por ligação de task em vez de por dependência;
* um módulo de aplicação necessário para que exista uma task `install*`, sem que nada dependa dele.

Modele esses casos como **arestas explícitas no grafo**, com um escopo que diga isso. Os escopos da
PoC são `api`, `implementation` e `testImplementation`
([`DependencyScope`](../build-logic/src/main/kotlin/dev/luisamartins/focus/graph/ProjectGraph.kt));
acrescentar um quarto escopo inerte, que afeta a composição do fecho mas não declara dependência
nenhuma, é uma mudança pequena em um enum e um bloco `when`, e é muito melhor que uma lista de
"sempre inclua estes" mantida à mão fora do grafo. Qualquer que seja a escolha, precisa haver
exatamente um lugar onde quem revisa procura a resposta para "por que este projeto está no meu
build".

### 7.4 Nunca configure projetos para descobrir o grafo

Esta é a regra que separa a abordagem daqui da do Focus. Não chame `evaluationDependsOn`, não itere
`project.configurations` em tempo de settings e não adicione
`gradle.rootProject { subprojects { ... } }` para calcular composição. O Focus faz as três coisas
`[F-COLLECT]` `[F-PLUGIN]`, e é por isso que focar lá custa uma configuração completa, por isso a task
dele é marcada como `notCompatibleWithConfigurationCache` `[F-CC]`, e por isso o pedido de feature de
Isolated Projects dele aponta a chamada `subprojects { }` como o bloqueio `[F-ISSUE44]`.

Leia um arquivo. Resolva um fecho. Chame `include`. Decisões de tempo de settings pertencem ao
settings, onde Isolated Projects trata os dados resultantes como imutáveis `[G-IP-IMMUTABLE]`.

### 7.5 `graphValidate` tem formato de PoC

O [`GraphValidateTask`](../build-logic/src/main/kotlin/dev/luisamartins/focus/root/FocusRootPlugin.kt)
checa quatro coisas: o arquivo de grafo está na forma canônica gerada, todo registro tem diretório,
todo registro tem um `build.gradle.kts`, e esse build script contém **nada além do plugin de módulo
compartilhado**. As três primeiras passam para produção sem mudança. A quarta é específica de uma
árvore gerada e vai falhar em todo módulo real; remova, ou substitua por uma checagem que você
realmente queira (por exemplo: o script aplica um dos seus convention plugins aprovados).

Não remova a checagem de forma canônica. É ela que impede que edições à mão se acumulem em um arquivo
que deveria ser gerado.

**Defeito conhecido no commit publicado.** Em um checkout sem modificação de `90bbd5c`, o
`./gradlew graphValidate` falha com exatamente um problema, "graph file is not in canonical form". A
causa é divergência de cabeçalho, não drift de grafo: o `tools/generate_graph.py` escreve uma sétima
linha de comentário (`# invocation: --features 128 --android-features 2 --seed 20261216`) que o
`ProjectGraph.Companion.HEADER` não contém, então `graph.serialize()` nunca consegue ser igual ao
arquivo de onde foi lido. Os 515 registros em si estão canônicos, ordenados por caminho de projeto, e
todas as outras checagens da task (diretório presente, build script presente e esperado, source root
presente) rodam e passam. Se você copiar essa task, faça do cabeçalho serializado a definição única
do cabeçalho, ou exclua as linhas de comentário da comparação; e rode a task uma vez em um checkout
limpo antes de transformá-la em gate de CI.

---

## 8. Fase 4: habilite a seleção para um time

Só agora o fluxo de alguém muda, e só para quem se voluntariar.

### 8.1 Linha de comando

Comandos da PoC, executáveis neste repositório exatamente como escritos:

```bash
./gradlew -Pfocus=feature-100 focusReport
cat build/focus/projects.txt
./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest :feature-100-test:jsNodeTest
./gradlew -Pfocus=feature-100,feature-007:api build
./gradlew -Pfocus=all focusReport
./gradlew graphValidate
./gradlew --project-dir build-logic test
```

Os comandos de focus report, `all`, padrão completo, `graphValidate` e `build-logic test` acima foram
reexecutados neste commit enquanto este guia era escrito; o `graphValidate` falha hoje na checagem de
forma canônica descrita na [§7.5](#75-graphvalidate-tem-formato-de-poc), que é um defeito no cabeçalho
gerado, não um problema de grafo. Os comandos de compilar e testar são os do README e foram
verificados na entrega original, não reexecutados aqui.

Os equivalentes de produção são os mesmos formatos com os seus caminhos e nomes de task; o nome da
propriedade é `FocusInput.PROPERTY`, então, se você renomeá-la, renomeie naquela constante única.

Repare no que o `gradleProperty` resolve `[G-GRADLEPROP]`: `-P` na linha de comando, propriedades de
sistema com prefixo `org.gradle.project.`, variáveis de ambiente com prefixo
`ORG_GRADLE_PROJECT_`, depois `gradle.properties` no Gradle User Home, na raiz do build e no diretório
de instalação do Gradle. Ele **não** lê `gradle.properties` de subprojeto nem propriedades de projeto
definidas dinamicamente. A consequência útil é que um job de CI pode definir
`ORG_GRADLE_PROJECT_focus`; a perigosa está na
[§9.4](#94-gradleproperties-sombreando-a-seleção).

### 8.2 IDE

Um sync de IDE não passa argumentos `-P`, então a seleção precisa vir de um arquivo ou do ambiente. É
essa a razão inteira de o `local.focus.properties` existir; ele é ignorado pelo git, e a variação de
benchmark `ide-file` não passa argumento nenhum de linha de comando
([`docs/benchmarks.md`](benchmarks.md), "IDE sync proxy").

```properties
# local.focus.properties, ignorado pelo git, na raiz do build
focus=feature-100
```

Três coisas para dizer ao seu time, por escrito:

* a mesma seleção é reproduzível na linha de comando com `-Pfocus=`, que é o que torna um relato de
  bug acionável;
* o arquivo precisa ficar fora do controle de versão e fora de qualquer diretório `build/`, que é a
  lição do arquivo de settings gerado do Focus ser apagado pelo `clean` `[F-OUT]` `[F-ISSUE23]`;
* o que se mede aqui é uma busca de modelo pela Tooling API, não um sync do Studio. O "unload modules"
  do próprio IntelliJ é um mecanismo diferente, local da IDE, com compromissos diferentes, e
  explicitamente não é compartilhado por controle de versão `[I-UNLOAD]`.

### 8.3 Tasks direcionadas e tasks agregadoras

Um nome de task sem qualificação é um *seletor*: roda aquela task no projeto de invocação e nos
subprojetos dele `[G-CLI-SEL]` `[G-TASKSEL]`. Em um build focado o conjunto de subprojetos é menor,
então `./gradlew test` significa algo mais estreito do que quem desenvolve espera. Consequências,
tiradas de [`docs/limitations.md`](limitations.md):

* tasks agregadoras ficam parciais, então o CI não pode rodar focado;
* qualquer coisa que percorra `allprojects` ou `subprojects` enxerga o subconjunto, o que inclui
  agregação de cobertura, relatórios de dependência e verificação de release;
* um caminho de task fora do fecho falha com "project not found", o que está correto e é fail-closed,
  mas não é a mensagem de erro que as pessoas associam a "esqueci de ampliar minha seleção".

Mitigação que não custa nada: a linha de log de ciclo de vida
(`focus: mode=... source=... selectors=... included=... graph=...`) é impressa em toda invocação.
Ensine as pessoas a lerem isso antes de abrir um bug, e cite a linha no seu template de issue.

### 8.4 Source sets e variantes

O focus seleciona **projetos**, não variantes, source sets ou configurations. Build types, product
flavours e test fixtures ficam intocados; o que muda é quais projetos existem no modelo
([`docs/research.md`](research.md) §2.5). Duas notas práticas para KMP:

* o layout de source set é idêntico nos dois modos para os projetos que os dois modos têm em comum, e
  é isso que torna barato alternar de modo para o estado da IDE;
* para módulos de biblioteca Android KMP, o `com.android.kotlin.multiplatform.library` é de variante
  única por design, com `androidMain` / `androidHostTest` / `androidDeviceTest` e opt-in explícito de
  teste `[A-KMP-PLUGIN]` `[A-KMP-MIGRATE]`, o que tira a maior parte da questão de variantes desta
  migração. Mantenha a aplicação de exemplo em um módulo `com.android.application` separado.

Habilite o target Android só nos módulos que precisam dele; a janela de Gradle suportada pelo AGP é
mais estreita que a do Kotlin ([`docs/limitations.md`](limitations.md),
[`docs/versions.md`](versions.md)).

---

## 9. Armadilhas que mordem em um monorepo real

### 9.1 Acessores de projeto type-safe

Acessores de projeto type-safe são um recurso incubadora, habilitado com
`enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` no arquivo de settings; os acessores derivam dos
caminhos de projeto (`:commons:utils:some:lib` vira `projects.commons.utils.some.lib`), e a própria
documentação do Gradle afirma que "projetos especificados incorretamente em scripts do Kotlin DSL
disparam erros de compilação" `[G-TYPESAFE]`. Como os acessores vêm dos caminhos de projeto do build,
um script que referencia um projeto excluído pela seleção atual não tem contra o que resolver, e a
falha chega como erro de compilação de script, não como diagnóstico de focus.

Este repositório **não** habilita o feature preview, então essa interação não é exercitada por nenhum
teste aqui; trate o parágrafo acima como um mecanismo documentado a verificar na sua própria fase de
sombra, não como resultado medido. Mitigações, da mais barata para a mais cara:

1. Coloque a checagem no job de sombra: construa uma seleção focada representativa e confirme que os
   scripts compilam. É uma linha a mais no conjunto de gates e conta a verdade sobre o seu build.
2. Mantenha as referências entre features apontando para projetos que estão sempre no fecho (um hub
   `platform`, como aqui), para que o conjunto de acessores de que um script precisa decorra das
   próprias dependências dele.
3. Se um script precisa referenciar um projeto do qual não depende, isso é um requisito que não é
   dependência: modele como aresta
   ([§7.3](#73-requisitos-que-não-são-dependência-e-arestas-internas-diretas)) para que o acessor
   exista sempre que o script existir.
4. Em último caso, use a notação `project(":path")` nos poucos scripts que precisarem; ela falha na
   execução em vez de na compilação, o que alguns times acham mais fácil de diagnosticar.

### 9.2 Configuração entre projetos em convention plugins

Este é o maior risco prático, e o que a PoC não consegue mostrar, porque o plugin raiz dela toca só o
projeto raiz e garante isso.

Qualquer lógica de build que alcance a árvore de projetos, tipicamente `allprojects { }` /
`subprojects { }` no script raiz ou dentro de um convention plugin, interage mal com um conjunto de
projetos que muda: ou ela passa a se aplicar silenciosamente a menos projetos que antes (mudança
silenciosa de comportamento), ou referencia um projeto que não está no modelo (falha dura). A issue
upstream do próprio Focus, "depois de rodar `:project:focus` projetos não relacionados falham ao
configurar", está aberta desde 2023 com oito comentários e sem caso reproduzível, e o mecanismo
plausível, dado o código dele, é exatamente esse padrão; o próprio plugin usa
`gradle.rootProject { subprojects { ... } }` `[F-ISSUE37]` `[F-PLUGIN]`.

Mitigações, em ordem de valor:

1. **Inventarie os alcances antes da Fase 4.** Faça grep de `allprojects`, `subprojects`,
   `project(":`, `rootProject.project`, `evaluationDependsOn` e `findProject` por toda a build logic e
   pelo script raiz. A contagem é o seu backlog real de migração.
2. **Converta cada um em convention plugin por projeto.** A orientação do Google para projetos grandes
   já recomenda `pluginManagement { includeBuild("build-logic") }` com convention plugins binários e
   tipados `[A-LARGE]`, e o Gradle 9 deprecia a busca implícita de propriedade e método em projetos
   pais como "fundamentalmente incompatível com Isolated Projects" `[G-IP-PARENT]`. Ou seja: este
   trabalho não é específico de focus; é o mesmo trabalho que Isolated Projects exige, o que torna
   fácil justificar o investimento.
3. **Faça os alcances restantes falharem alto.** `findProject(":x") ?: error(...)` é melhor que um
   nulo silencioso.
4. **Coloque no gate.** Um build focado de uma seleção representativa, no CI, pega a regressão no dia
   em que alguém adicionar um `subprojects { }` novo.

### 9.3 Relatórios e verificações que percorrem o build inteiro

Agregação de cobertura, verificação de dependency locking, relatórios de licença e checagens de
release precisam rodar sem focus. Não tente deixá-los cientes da seleção; rode-os no job de CI em modo
completo que você vai manter de qualquer jeito
([§12.1](#121-o-ci-não-pode-rodar-focado)).

### 9.4 `gradle.properties` sombreando a seleção

Como a seleção é uma propriedade Gradle, uma linha `focus=` commitada no `gradle.properties` da raiz
do build, ou exportada como `ORG_GRADLE_PROJECT_focus` em um perfil de shell, fixa uma seleção para
todo mundo que herdar aquilo `[G-GRADLEPROP]`. O sintoma é "o CI está verde mas o build do meu colega
pula metade do repositório", e é invisível a menos que se leia a linha de log.

Mitigações: nunca commitar `focus=` em um arquivo de propriedades versionado; adicionar uma asserção
de CI de que o `gradle.properties` versionado não contém chave de seleção; e confiar no campo
`source=` impresso, que nomeia exatamente qual entrada venceu (`-Pfocus`, `env GRADLE_KMP_FOCUS`,
`local.focus.properties` ou `default`).

### 9.5 Grafo desatualizado e cache

O [`GraphLoader`](../build-logic/src/main/kotlin/dev/luisamartins/focus/graph/GraphLoader.kt) faz
cache do grafo lido com chave de caminho absoluto, data de modificação e tamanho, então um grafo
editado nunca é servido desatualizado dentro de um daemon. Duas coisas decorrem disso para produção:
um grafo escrito por uma task dentro de um diretório de build seria uma entrada cuja identidade muda
debaixo de você (mais um motivo para o grafo não ser saída de task), e qualquer ferramenta que
reescreva o grafo com tamanho e data inalterados, como um checkout agressivo, é o único caso capaz de
enganar a chave. Gerar o grafo no CI e commitá-lo, ou verificá-lo com `--check`, elimina a dúvida.

A PoC também aceita `-Pfocus.graph=<caminho relativo>` para apontar para um arquivo de grafo
alternativo, que é como uma migração pode rodar o grafo antigo e o candidato lado a lado sem criar
branch.

---

## 10. Diagnóstico

O que o mecanismo entrega de fábrica, e o que pedir primeiro quando alguém relatar algo estranho:

| Sinal | De onde vem | O que responde |
| --- | --- | --- |
| `focus: mode=... source=... selectors=... requested=... included=... graph=...` | `FocusSettingsPlugin`, em toda invocação | qual entrada venceu, e quantos projetos foram incluídos de quantos declarados |
| `build/focus/projects.txt` | `focusReport`; modo, origem, seletores, conjunto solicitado, arquivo de grafo, contagens, e depois cada projeto incluído com seu diretório | a composição exata, como um arquivo que dá para dar diff |
| lista de falhas do `graphValidate` | `GraphValidateTask`, todos os problemas de uma vez | drift entre o grafo e a árvore de trabalho |
| mensagens fail-closed de seletor | `ProjectGraph.expand`, com lista de sugestões | erros de digitação, kind errado, seletores que não casam com nada |
| `focus: project :x applies ... but is not declared in <graph>` | `KmpModulePlugin` | um módulo que existe em disco mas não está no grafo |

Duas convenções que valem a pena adotar: exigir a linha de log `focus:` em todo relato de bug, e fazer
da saída do `focusReport` um artefato do job de sombra do CI, para que uma regressão de composição
seja um diff, não uma discussão.

---

## 11. Publicação e paridade de consumidor

### 11.1 O que a PoC provou

O [`scripts/publish_check.sh`](../scripts/publish_check.sh) publica em um repositório local de
**arquivos**; nada é enviado para lugar nenhum, e não existe credencial neste repositório. Ele prova
quatro coisas, nesta ordem:

1. publicar em staging só o `:feature-100-api` produz um repositório cujo Gradle Module Metadata
   carrega as variantes reais de target (`jvmApiElements`, `jsApiElements`, ...);
2. um **build consumidor separado** ([`verification/consumer`](../verification/consumer)) que não sabe
   nada sobre o produtor falha contra esse repositório só com a folha, com
   `Could not find dev.luisamartins.focus:platform:0.1.0`, porque a aresta `api` está no metadata mas
   a dependência nunca foi publicada;
3. publicar em staging o fecho focado faz o mesmo consumidor compilar e passar, com os valores
   transitivos `platform@jvm` e `platform-core@jvm` verificados por asserção;
4. em separado, o benchmark pareado de `publish` mostra as duas variantes executando as mesmas 13
   tasks e escrevendo um repositório de 80 arquivos idêntico byte a byte, verificado por digest
   ([`docs/benchmarks.md`](benchmarks.md)).

É essa a afirmação inteira: **uma publicação focada está correta para aquilo que ela publica, e uma
folha sozinha não é um release.**

### 11.2 Paridade de staging no seu próprio build

Reproduza a mesma checagem de dois lados antes de permitir que qualquer invocação focada publique
coisa alguma:

```bash
# PoC, exatamente como entregue
scripts/publish_check.sh feature-100

# equivalente ilustrativo de produção
./gradlew -Pfocus=<selection> -PstagingDir=build/staging-closure publishAllPublicationsToStagingRepository
./gradlew --project-dir verification/consumer -PstagingRepo=<abs path> -Pcoordinates=<group:artifact:version> test
```

O consumidor precisa ser um build independente, resolvendo só a partir do repositório de staging, sem
`includeBuild` e sem dependência de projeto de volta para o produtor. Um consumidor dentro do mesmo
build não prova nada, porque ele resolve dependências de projeto em vez de metadata publicado.

### 11.3 Irmãos e transitivos faltando ou não publicados

Três modos de falha distintos, que vale nomear separadamente porque produzem erros diferentes:

* **Transitivo não publicado.** O POM e o module metadata referenciam uma coordenada que não está no
  repositório de staging. Pego pelo caso 2 da §11.2; a correção é publicar o fecho, não podar o
  metadata.
* **Targets KMP não publicados.** Uma biblioteca Kotlin Multiplatform publica uma publicação Maven por
  target mais uma publicação raiz guarda-chuva (`kotlinMultiplatform`) que referencia as demais.
  Publicar só a raiz escreve um arquivo `*.module` descrevendo as publicações específicas de target
  "mas os targets em si continuam não publicados" `[K-PUB]`. Sob uma seleção focada, você consegue
  produzir exatamente isso se a seleção inclui o módulo mas o seu seletor de task não cobre as
  publicações de target dele: use `publishAllPublicationsTo<Repo>` ou `publishToMavenLocal`
  `[K-PUB]`.
* **Artefatos Android.** "Por padrão, nenhum artefato de uma biblioteca Android é publicado"; Android
  exige configuração explícita `[K-PUBANDROID]`.

Requisitos de host entram na mesma conversa: Kotlin/Native compila artefatos `.klib` de forma cruzada
a partir de qualquer host, mas um Mac é necessário quando há dependências de cinterop, integração com
CocoaPods ou binários Apple finais a construir ou testar, e **todos os artefatos devem ser publicados
a partir de um único host para evitar publicações duplicadas** `[K-HOST]`. Nenhum target Apple foi
exercitado neste repositório.

### 11.4 Coordenadas e ordem de release

Uma publicação focada publica um subconjunto, então coordenadas e ordenação viram problema seu:

* **Alinhamento de versão.** Todo módulo do fecho precisa ser publicado em uma versão que o consumidor
  consiga resolver em conjunto. Na PoC, grupo e versão vêm de um lugar só
  (`KmpModulePlugin.GROUP` / `VERSION`, sobrescrevíveis com `-Pfocus.version`); em produção, mantenha
  a fonte única equivalente e nunca deixe uma publicação focada inventar uma versão que o release
  completo não conhece.
* **Ordem.** Publique o fecho, não a folha, e publique dependências antes de dependentes dentro de um
  repositório de staging. A checagem de dois lados da §11.2 transforma uma ordem errada em falha de
  teste em vez de incidente de consumidor.
* **O release completo continua sendo a autoridade.** Até a fase de sombra da
  [§12](#12-ci-sombra-primeiro-gates-sempre) mostrar paridade por um ciclo inteiro de release, uma
  publicação focada é uma conveniência de *staging* e o pipeline de release sem focus continua sendo o
  que entrega. Não troque os dois na base de um teste de consumidor verde.

Nenhuma credencial de produção, nenhum deploy ao vivo e nenhum repositório remoto está envolvido em
qualquer parte deste guia. Tudo acima roda contra um repositório local de arquivos.

---

## 12. CI: sombra primeiro, gates sempre

### 12.1 O CI não pode rodar focado

Enuncie como regra, com o motivo: o focus remove projetos, então tasks agregadoras ficam parciais
([`docs/limitations.md`](limitations.md)). O job em modo completo fica exatamente como está, e segue
sendo o gate de merge, durante a migração inteira.

### 12.2 O job de sombra

Acrescente um segundo job, não bloqueante, que rode seleções focadas em paralelo com o job de verdade.
Ele deve:

* escolher um conjunto pequeno de seleções representativas (uma folha, uma feature, uma entre
  features, uma `all`), definidas por `ORG_GRADLE_PROJECT_focus` ou pela variável de ambiente;
* publicar `build/focus/projects.txt` e a linha de log `focus:` como artefatos;
* rodar o conjunto de gates abaixo;
* reportar, nunca bloquear.

Promova a bloqueante só depois de ficar verde por um período definido sobre tráfego real.

### 12.3 O conjunto de gates

Oito gates. Cada um existe porque a ausência dele produz um incidente específico.

| # | Gate | O que pega | Análogo na PoC |
| --- | --- | --- | --- |
| 1 | **Drift de composição e de arestas** | o grafo não bate mais com o build | `graphValidate`, mais o diff da §6.2 |
| 2 | **Seleções desconhecidas falham** | um erro de digitação ampliando ou estreitando o build em silêncio | `-Pfocus=feature-999`, `-Pfocus=feature-100:widget`, `-Pfocus.scopes` sem seleção |
| 3 | **Arestas faltando** | um fecho pequeno demais | build focado de uma seleção cujo fecho precisa conter um irmão conhecido; verificar que ele aparece em `projects.txt` |
| 4 | **Paridade positiva** | focado e completo discordando sobre o mesmo trabalho | as mesmas tasks nos dois modos, caminhos de task e desfechos idênticos, saídas idênticas onde dá para comparar |
| 5 | **Isolamento negativo** | scripts excluídos sendo avaliados mesmo assim | [`scripts/poison_check.sh`](../scripts/poison_check.sh) |
| 6 | **Hosts, targets KMP e consumidor limpo** | uma publicação que não dá para consumir | [`scripts/publish_check.sh`](../scripts/publish_check.sh) mais [`verification/consumer`](../verification/consumer) |
| 7 | **Nenhuma publicação a partir de invocação focada** | um release parcial chegando a um repositório real | verificar que a origem de seleção do pipeline de release é `default` |
| 8 | **O grafo é fail-closed** | um grafo corrompido degradando para "construir tudo" | os 33 testes de unidade em `build-logic/src/test` |

O gate 4 merece uma frase de precisão: paridade significa os mesmos caminhos de task com os mesmos
desfechos e as mesmas saídas, não a mesma duração. O benchmark de publicação é o modelo a copiar,
porque ele tira o fingerprint do repositório produzido e se recusa a reportar um tempo quando os
digests divergem ([`docs/benchmarks.md`](benchmarks.md)).

### 12.4 Dependências reversas são outro problema

O fecho é **só para a frente**. Se `:feature-007-impl` está focado, os módulos que dependem dele não
estão no build, e nenhuma task que precisasse deles existe. Isso está certo para "construir esta
feature" e errado para "conferir que eu não quebrei ninguém"; o mecanismo não resolve isso, e o Focus
também não, porque nada nele calcula arestas reversas `[F-COLLECT]`
([`docs/research.md`](research.md) §2.4).

Escolha uma de duas respostas e registre:

* **O CI roda sem focus.** A segurança quanto a dependências reversas vem do build completo em cada
  merge. É o padrão, e não custa nada de novo.
* **O CI calcula o fecho reverso a partir do mesmo grafo.** Se você quer CI por módulos afetados,
  inverta a lista de arestas que você já tem; o arquivo de grafo é a entrada certa porque é declarativo
  e barato de ler. Depois lembre da ressalva de que arestas declaradas podem deixar passar as
  substituídas ou dinâmicas `[G-DEPPROJ]`, então um job de módulos afetados construído sobre elas
  precisa de uma execução completa periódica para continuar honesto.

De um jeito ou de outro, o build focado de quem desenvolve não é evidência de que os consumidores
ainda compilam.

---

## 13. Métricas que sobrevivem a uma revisão

Copie o protocolo de [`docs/benchmarks.md`](benchmarks.md) em vez de inventar um, porque são os
controles dele que tornam os números defensáveis:

* um `GRADLE_USER_HOME` local do experimento, sem init script global, sem build scan, sem cache remoto;
* Gradle, KGP e JDK fixados;
* dependências baixadas uma vez e, depois disso, toda execução cronometrada em `--offline`;
* uma rodada de aquecimento descartada por cenário e variante;
* variantes em **pares alternados com a ordem invertida dentro de cada par**, para que a deriva da
  máquina não favoreça um lado;
* `n = 5` execuções medidas por variante por cenário, reportadas como mediana com MAD, mais mínimo e
  máximo;
* cada execução registra tempo de relógio, duração reportada pelo Gradle, **o número de projetos
  configurados** e as contagens de desfecho de task, para que uma execução mais rápida que fez menos
  trabalho fique visível como tal.

Duas regras além disso:

1. **As mesmas tasks, nos dois lados.** Se os lados rodam conjuntos de task diferentes, você está
   medindo escopo, não focus. Declare a lista de tasks na tabela de resultados.
2. **Reporte tamanho de amostra, dispersão e escopo com todo número.** Uma mediana sem `n` e sem MAD
   não é medição, e um número sem a contagem de projetos configurados não dá para conferir.

Cenários que vale ter: só configuração, up-to-date, compilação a frio de um conjunto fixo de módulos,
publicação e o proxy de IDE. Para a IDE, seja explícito de que uma busca de modelo pela Tooling API é
um proxy; se você quer um número de sync real, o `gradle-profiler` tem blocos de cenário `idea-sync` e
`studio-sync` e suporta IntelliJ IDEA 2026.1+ e Android Studio Quail (2026.1)+ `[P-SYNC]`.

---

## 14. Promoção e rollback

### 14.1 Escada de promoção

| Passo | O que muda | Critério de saída |
| --- | --- | --- |
| 0 | nada; linha de base registrada | linha de base ajustada commitada ([§4](#4-fase-0-uma-linha-de-base-honesta)) |
| 1 | grafo gerado, não consumido | diff de composição limpo, zero arestas faltando, por um período definido |
| 2 | plugin de settings aplicado, padrão completo | CI em modo completo inalterado e verde; linha de log presente |
| 3 | um time opta por usar localmente | conjunto de gates verde; sem aumento de relatos relacionados a build naquele time |
| 4 | job de sombra adicionado, não bloqueante | verde sobre tráfego real por um período definido |
| 5 | seleções focadas documentadas para todo mundo, ainda opcionais | números medidos publicados com `n`, MAD e contagens de projetos configurados |
| 6 | job de sombra promovido a bloqueante | todos os oito gates impostos |

Uma publicação focada nunca entra nesta escada como substituta do pipeline de release
([§11.4](#114-coordenadas-e-ordem-de-release)).

### 14.2 Rollback

Três níveis, do mais barato para o mais caro:

```bash
# 1. uma pessoa, um build: pare de selecionar
rm -f local.focus.properties
unset GRADLE_KMP_FOCUS
./gradlew focusReport            # esperado: mode=full, source=default, included == graph
```

```bash
# 2. quem quer um build completo explícito sem apagar estado
./gradlew -Pfocus=all focusReport   # esperado: included == graph, source=-Pfocus
```

3. **A migração inteira.** Reverta a linha `plugins { id("...focus.settings") }` do
   `settings.gradle.kts` de volta para o mecanismo de include anterior. Isso só funciona se o
   mecanismo anterior ainda estiver no controle de versão, e é por isso que a Fase 3 não deve apagar o
   conteúdo do `settings.gradle.kts` antigo; guarde-o até o passo 6 da escada.

Os dois primeiros níveis são exercitados neste repositório: o caminho de padrão completo é o que todo
comando sem focus do README faz, e `-Pfocus=all` é um caminho de código com teste de unidade. O nível
3 é a reversão de um commit e não é exercitado aqui; escreva-o no seu runbook e teste uma vez, em uma
branch, antes de precisar dele.

### 14.3 O modo completo não desfaz uma migração de grafo quebrada

Seja bem claro sobre isto com o seu time, porque é o único ponto em que "é só desligar" está errado.

Mudar para modo completo remove a *seleção*. Não restaura o *grafo*. Depois que o plugin de settings é
quem chama o `include`, modo completo quer dizer "todo registro do arquivo de grafo"; logo, se a
migração perdeu um projeto, mapeou um diretório errado ou perdeu uma aresta, o build completo está
errado exatamente do mesmo jeito que o focado estava, só que maior. Os sintomas são um projeto
faltando, um projeto configurado contra o diretório errado ou uma dependência de projeto não
resolvida, e nenhum deles melhora ao desdefinir uma propriedade.

O desfazer de verdade para um defeito de grafo é um entre: corrigir o registro no grafo e rodar o
`graphValidate` de novo; apontar para um grafo sabidamente bom com `-Pfocus.graph=`; ou reverter para o
mecanismo de include anterior, como no nível 3 acima. O diff de composição da Fase 2 existe para que
essa situação seja pega antes que alguém dependa dela.

---

## 15. Versões: três perguntas diferentes

Mantenha estas três separadas na sua própria documentação, exatamente como
[`docs/versions.md`](versions.md) faz; a maioria dos textos sobre builds focados mistura tudo.

1. **Piso de API.** O que o mecanismo em si precisa: `Plugin<Settings>`, `Settings.include(String)`,
   `ProjectDescriptor.setProjectDir(File)` e `Settings.getProviders()`. Nada é `@Incubating`, então não
   é a lógica de focus que limita a sua faixa de versões.
2. **Suporte declarado pelo fornecedor.** O que JetBrains e Google prometem para KGP e AGP, lido das
   tabelas deles. São declarações, não resultados. A interseção para um projeto KMP que também mira
   Android é mais estreita que "o mais novo de tudo", e é por isso que este repositório fixa o Gradle
   9.8.1 em vez do lançamento mais recente.
3. **Combinações testadas.** O que de fato foi executado, por variação, com as variações não
   executadas dizendo isso. [`docs/versions.md`](versions.md) é a autoridade; a tabela de matriz de
   versões no [README](../README.pt-BR.md) é gerada a partir de
   `benchmarks/results/version-matrix.csv` por [`scripts/version_matrix.sh`](../scripts/version_matrix.sh).

Quando for reportar a sua própria adoção, use os mesmos três títulos. A primeira pergunta de quem
revisa vai ser "qual destes é esse número", e a divisão em três responde antes de a pergunta aparecer.

---

## 16. Mantenha mínimo

A tentação nesta migração é construir um framework. Resista; o mecanismo tem cerca de 700 linhas de
Kotlin, e isso é uma qualidade.

**Não exija:**

* **TSV.** A PoC usa um arquivo separado por tabulação porque dá bom diff e é trivial de parsear. Um
  arquivo de propriedades, um JSON ou o seu arquivo de settings já gerado servem igual. O que importa
  é estar versionado, ser revisável em um pull request e ser lido sem configurar projetos.
* **Uma DSL de seletores.** A gramática da PoC (`feature`, `feature:kind`, `:path`, `all`) existe
  porque os módulos dela são uniformes. Comece só com caminhos de projeto; acrescente gramática quando
  alguém pedir duas vezes.
* **Um plugin para ser dono do grafo.** Se a opção A da
  [§5.1](#51-dois-grafos-permanentes-é-o-modo-de-falhar) serve, o grafo é artefato gerado e a única
  lógica que você mantém é o filtro em tempo de settings.
* **Consciência de variante ou de configuration.** O focus seleciona projetos. Todo o resto fica onde
  está.
* **Uma abstração sobre a API do Gradle.** Duas chamadas, `include` e `setProjectDir`, com um cálculo
  de fecho no meio. Se a sua versão for muito maior que isso, o tamanho extra é política sua, e deve
  ser revisável como tal.

**Exija, sim:** uma fonte única de verdade, um resolvedor fail-closed, um gate de drift, um diff de
composição antes da primeira virada de chave, e a linha de log em toda invocação.

---

## 17. Fontes

Os links relativos deste documento apontam para arquivos deste repositório; eles são a evidência
primária.

* [`docs/design.md`](design.md): como a filtragem funciona.
* [`docs/limitations.md`](limitations.md): o que ela custa, e os não objetivos. Leia antes de prometer
  qualquer coisa.
* [`docs/benchmarks.md`](benchmarks.md): protocolo de medição, controles, cenários e resultados.
* [`docs/versions.md`](versions.md): piso de API, faixas declaradas pelos fornecedores e as variações
  de fato executadas, mantidas separadas.
* [`docs/android.md`](android.md): o exemplo Android, o emulador dedicado dele e o que foi verificado
  nele.
* [`docs/research.md`](research.md): pesquisa de escritório sobre o Dropbox Focus, as opções nativas do
  Gradle e o caminho de adoção. **Nenhuma medição.**
* [`docs/sources.md`](sources.md): as chaves de citação usadas neste documento e no `research.md`, com
  a URL primária ou o arquivo fonte de cada uma.

As chaves de citação usadas acima resolvem em [`docs/sources.md`](sources.md): `[A-KMP-MIGRATE]`,
`[A-KMP-PLUGIN]`, `[A-LARGE]`, `[F-CC]`, `[F-COLLECT]`, `[F-ISSUE23]`, `[F-ISSUE37]`,
`[F-ISSUE44]`, `[F-ISSUE54]`, `[F-OUT]`, `[F-PLUGIN]`, `[F-PR55]`, `[G-CLI-SEL]`, `[G-COD]`,
`[G-DEPPROJ]`, `[G-DESC]`, `[G-FLAT]`, `[G-GRADLEPROP]`, `[G-INCLUDE]`, `[G-IP-IMMUTABLE]`,
`[G-IP-PARENT]`, `[G-NOC]`, `[G-NOC8]`, `[G-PD]`, `[G-SETTINGS-ONE]`, `[G-TASKSEL]`, `[I-UNLOAD]`,
`[K-HOST]`, `[K-PUB]`, `[K-PUBANDROID]`, `[P-MEASURE]`, `[P-SYNC]`, `[T-GRAB]`, `[T-JB]`.

Uma chave é introduzida por este documento e não está no `research.md`:

| Id | O quê | Onde |
|---|---|---|
| G-TYPESAFE | Acessores de projeto type-safe são "um recurso incubadora que precisa ser habilitado explicitamente" via `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` no arquivo de settings; "os acessores de projeto são baseados nos caminhos de projeto", `:commons:utils:some:lib` vira `projects.commons.utils.some.lib`, kebab-case e snake_case viram camel case; "projetos especificados incorretamente em scripts do Kotlin DSL disparam erros de compilação" | `userguide/declaring_dependencies_basics.md` seção "Type-safe project dependencies", Gradle 9.9.4, lido em 16 de dezembro de 2026 |
