# Versions: public API, vendor-supported ranges, and what was actually tested

Three different things get confused in posts about focused builds. They are kept apart here.

## 1. The Gradle API this project depends on

The focusing mechanism uses only long-standing, non-incubating public API:

| API | Since | Used for |
| --- | --- | --- |
| `Plugin<Settings>` | Gradle 1.x | the settings plugin itself |
| `Settings.include(String)` | Gradle 1.x | including the selected projects |
| `ProjectDescriptor.setProjectDir(File)` | Gradle 1.x | the flat path to nested directory mapping |
| `ProviderFactory.gradleProperty` / `environmentVariable` | Gradle 6.1 / 6.5 | reading the selection |

Nothing here is `@Incubating`, so the mechanism itself is not what constrains the version range.
What constrains it is the Kotlin and Android plugins layered on top.

## 2. Vendor-declared supported ranges

From the Kotlin Gradle plugin compatibility table and the AGP release notes, as published by
JetBrains and Google:

| KGP | Gradle (min-max fully supported) | AGP (min-max) |
| --- | --- | --- |
| 2.5.0 | 8.14 - 9.8.1 | 8.8.2 - 9.4.1 |
| 2.4.20 - 2.4.21 | 7.6.3 - 9.7.0 | 8.5.2 - 9.3.1 |

AGP 9.4 itself requires Gradle 9.6.0 or newer, SDK Build Tools 36.0.0, and JDK 17 or newer, and
supports up to API level 37.

The intersection that is *fully supported by both vendors at once*, for a multiplatform project
that also targets Android, is therefore:

* **Gradle 9.6.0 - 9.8.1**
* **KGP 2.5.0**
* **AGP 9.4.1**
* **JDK 17+** (Gradle 9.x runs on 17 through 27)

Taking "the latest of everything" lands outside that intersection: at the time of writing the
latest Gradle is 9.9.4 (above KGP 2.5.0's declared maximum of 9.8.1) and the latest AGP is 9.5.3
(above KGP 2.5.0's declared maximum of 9.4.1). That is why this repository pins **Gradle 9.8.1**,
the top of the supported window, rather than the newest release.

## 3. What was actually executed here

Measured on one Linux x86_64 machine (16 cores, 31 GiB RAM), JDK 21.0.13.1, on the 515-project
graph. `scripts/version_matrix.sh` produces `benchmarks/results/version-matrix.csv`; the table below is
that file.

<!-- VERSION_MATRIX_RESULTS -->

| Gradle | KGP | AGP | focused JVM + JS tests | focused configuration | focused Android APK |
| --- | --- | --- | --- | --- | --- |
| 8.14.9 | 2.5.0 | 8.13.2 | pass | pass | not run |
| 9.6.0 | 2.4.21 | 9.3.1 | pass | pass | not run |
| 9.6.0 | 2.5.0 | 9.4.1 | pass | pass | pass |
| 9.8.1 | 2.5.0 | 9.4.1 | pass | pass | pass |
| 9.9.4 | 2.5.0 | 9.4.1 | pass | pass | pass |

<!-- /VERSION_MATRIX_RESULTS -->

Scope of the claim: these arms ran the focused Kotlin/JVM + Kotlin/JS tests, the configuration
report, and (where AGP's own minimum allows it) the Android debug APK. They are smoke tests of the
focusing mechanism across versions, not a statement that every Gradle feature works on every arm.

## Third-party distribution and support exception

The only non-Gradle components in the stack are the Kotlin Gradle plugin and the Android Gradle
plugin, both resolved from their vendors' repositories (Maven Central and `dl.google.com`). There
is **no third-party focusing library**: the focusing logic is this repository's own ~700 lines of
Kotlin against Gradle public API, so it cannot be abandoned upstream.

Supply chain controls:

* the Gradle wrapper pins `distributionSha256Sum` in `gradle/wrapper/gradle-wrapper.properties`,
  taken from Gradle's published `.sha256` file;
* every distribution used by the version matrix is verified against `gradle/distributions.sha256`
  before it is unpacked;
* KGP and AGP versions are pinned (overridable only through explicit `-Pfocus.kgpVersion` /
  `-Pfocus.agpVersion` properties, which exist for the matrix);
* publishing targets a local file repository only; nothing in this repository uploads anywhere.
