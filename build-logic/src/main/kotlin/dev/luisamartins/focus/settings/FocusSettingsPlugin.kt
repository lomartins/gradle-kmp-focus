package dev.luisamartins.focus.settings

import dev.luisamartins.focus.graph.FocusInput
import dev.luisamartins.focus.graph.FocusResolution
import dev.luisamartins.focus.graph.GraphLoader
import dev.luisamartins.focus.graph.ProjectGraph
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.api.logging.Logging
import java.io.File

/**
 * Filters the Gradle project graph before any project is configured.
 *
 * Only `org.gradle.api.initialization.Settings` public API is used: [Settings.include] and
 * [org.gradle.api.initialization.ProjectDescriptor.setProjectDir]. Projects that are not part of
 * the requested closure are never included, so their build scripts are never read.
 */
class FocusSettingsPlugin : Plugin<Settings> {

    override fun apply(settings: Settings) {
        val logger = Logging.getLogger(FocusSettingsPlugin::class.java)
        val rootDir: File = settings.rootDir
        val providers = settings.providers
        val graphOverride = providers.gradleProperty(FocusInput.GRAPH_PROPERTY).orNull
        val graphFile = GraphLoader.graphFile(rootDir, graphOverride)
        val graph: ProjectGraph = GraphLoader.load(graphFile)
        graph.validate()

        val request = FocusInput.request(
            rootDir = rootDir,
            gradleProperty = FocusInput.Lookup { key -> providers.gradleProperty(key).orNull },
            environment = FocusInput.Lookup { key -> providers.environmentVariable(key).orNull },
        )
        val resolution: FocusResolution = graph.resolve(request)

        resolution.projects.forEach { node ->
            settings.include(node.path)
            val descriptor = settings.project(node.path)
            descriptor.projectDir = File(rootDir, node.relativeDir)
        }

        logger.lifecycle(
            "focus: mode={} source={} selectors={} requested={} included={} graph={}",
            resolution.mode,
            request.source,
            if (request.selectors.isEmpty()) "<none>" else request.selectors.joinToString(","),
            resolution.requested.size,
            resolution.projects.size,
            graph.nodes.size,
        )
    }
}
