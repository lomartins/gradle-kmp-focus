package dev.luisamartins.focus.graph

import java.io.File
import java.util.Properties

/**
 * Resolves the focus selection from, in order of precedence:
 *
 * 1. the Gradle property `focus` (`-Pfocus=...`, `gradle.properties`, `~/.gradle/gradle.properties`);
 * 2. the environment variable `GRADLE_KMP_FOCUS`;
 * 3. the git-ignored file `local.focus.properties` (key `focus`), which is how an IDE sync is
 *    reproduced: IntelliJ/Android Studio sync without command line arguments, so the selection has
 *    to come from a file or the environment.
 *
 * Module kinds can be restricted with `focus.scopes` / `GRADLE_KMP_FOCUS_SCOPES` /
 * `focus.scopes` in the local file; it only narrows feature-wide selectors.
 */
object FocusInput {

    const val PROPERTY: String = "focus"
    const val SCOPES_PROPERTY: String = "focus.scopes"
    const val GRAPH_PROPERTY: String = "focus.graph"
    const val ENVIRONMENT: String = "GRADLE_KMP_FOCUS"
    const val SCOPES_ENVIRONMENT: String = "GRADLE_KMP_FOCUS_SCOPES"
    const val LOCAL_FILE: String = "local.focus.properties"

    /** A value provider, so the same code works from a `Settings` and from a `Project`. */
    fun interface Lookup {
        fun get(key: String): String?
    }

    fun localProperties(rootDir: File): Properties {
        val properties = Properties()
        val file = File(rootDir, LOCAL_FILE)
        if (file.isFile) file.inputStream().use { properties.load(it) }
        return properties
    }

    fun request(rootDir: File, gradleProperty: Lookup, environment: Lookup): FocusRequest {
        val local = localProperties(rootDir)
        val fromProperty = gradleProperty.get(PROPERTY)
        val fromEnvironment = environment.get(ENVIRONMENT)
        val fromLocalFile = local.getProperty(PROPERTY)
        val source: String
        val raw: String?
        if (fromProperty != null) {
            source = "-P" + PROPERTY
            raw = fromProperty
        } else if (fromEnvironment != null) {
            source = "env " + ENVIRONMENT
            raw = fromEnvironment
        } else if (fromLocalFile != null) {
            source = LOCAL_FILE
            raw = fromLocalFile
        } else {
            source = "default"
            raw = null
        }
        val selectors = splitSelectors(raw)
        if (raw != null && raw.isNotBlank() && selectors.isEmpty()) {
            throw FocusSelectionException(
                "focus: " + source + " was set to '" + raw + "' which contains no usable selector; " +
                    "unset it for a full build or pass -Pfocus=<feature>[:<kind>]"
            )
        }
        val rawScopes = gradleProperty.get(SCOPES_PROPERTY)
            ?: environment.get(SCOPES_ENVIRONMENT)
            ?: local.getProperty(SCOPES_PROPERTY)
        val kinds = splitKinds(rawScopes)
        if (selectors.isEmpty() && kinds.isNotEmpty()) {
            throw FocusSelectionException(
                "focus: " + SCOPES_PROPERTY + "=" + rawScopes + " was given without a focus selection; " +
                    "scopes only narrow an existing -Pfocus=<feature> selection"
            )
        }
        return FocusRequest(selectors, kinds, source)
    }

    fun splitSelectors(raw: String?): List<String> {
        if (raw == null) return emptyList()
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        val tokens = trimmed.split(',', ' ', '\n', '\t').map { it.trim() }
        if (tokens.any { it.isEmpty() } && tokens.count { it.isNotEmpty() } > 0 && trimmed.contains(",,")) {
            throw FocusSelectionException(
                "focus: selector list '" + raw + "' contains an empty entry; remove the duplicated separator"
            )
        }
        return tokens.filter { it.isNotEmpty() }.distinct()
    }

    fun splitKinds(raw: String?): Set<ModuleKind> {
        if (raw == null || raw.isBlank()) return emptySet()
        return raw.split(',', ' ').map { it.trim() }.filter { it.isNotEmpty() }.map { token ->
            ModuleKind.values().firstOrNull { it.id == token }
                ?: throw FocusSelectionException(
                    "focus: unknown scope '" + token + "' in " + SCOPES_PROPERTY +
                        " (known scopes: " + ModuleKind.ids.joinToString(", ") + ")"
                )
        }.toSet()
    }
}
