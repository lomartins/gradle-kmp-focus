package dev.luisamartins.focus.root

import dev.luisamartins.focus.graph.FocusInput
import dev.luisamartins.focus.graph.GraphLoader
import dev.luisamartins.focus.graph.ModuleKind
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register
import java.io.File

/** Reporting and validation tasks for the focused build. Applied to the root project only. */
class FocusRootPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        check(project == project.rootProject) {
            "dev.luisamartins.focus.root must be applied to the root project, not " + project.path
        }
        val graphOverride = project.providers.gradleProperty(FocusInput.GRAPH_PROPERTY).orNull
        val graphFile = GraphLoader.graphFile(project.rootDir, graphOverride)
        val graph = GraphLoader.load(graphFile)
        // Recomputed from the same inputs the settings plugin used, so the report never relies on
        // state smuggled between the settings and project stages.
        val request = FocusInput.request(
            rootDir = project.rootDir,
            gradleProperty = FocusInput.Lookup { key -> project.providers.gradleProperty(key).orNull },
            environment = FocusInput.Lookup { key -> project.providers.environmentVariable(key).orNull },
        )
        val resolution = graph.resolve(request)
        val focusMode = resolution.mode
        val focusSource = request.source
        val focusSelectors = request.selectors.joinToString(",")
        val focusRequested = resolution.requested.joinToString(",") { it.path }

        project.tasks.register<FocusReportTask>("focusReport") {
            group = "focus"
            description = "Lists every project the current selection included, with its directory."
            mode.set(focusMode)
            source.set(focusSource)
            selectors.set(focusSelectors)
            requested.set(focusRequested)
            graphSize.set(graph.nodes.size)
            graphPath.set(graphFile.absolutePath)
            includedPaths.set(project.provider { project.allprojects.map { it.path + "\t" + it.projectDir } })
            reportFile.set(project.layout.buildDirectory.file("focus/projects.txt"))
            outputs.upToDateWhen { false }
        }

        project.tasks.register<GraphValidateTask>("graphValidate") {
            group = "focus"
            description = "Checks the project graph against the working tree: dirs, build scripts, drift."
            rootDir.set(project.layout.projectDirectory)
            graphPath.set(graphFile.absolutePath)
            outputs.upToDateWhen { false }
        }
    }
}

abstract class FocusReportTask : DefaultTask() {
    @get:Input abstract val mode: Property<String>
    @get:Input abstract val source: Property<String>
    @get:Input abstract val selectors: Property<String>
    @get:Input abstract val requested: Property<String>
    @get:Input abstract val graphSize: Property<Int>
    @get:Input abstract val graphPath: Property<String>
    @get:Input abstract val includedPaths: ListProperty<String>
    @get:OutputFile abstract val reportFile: RegularFileProperty

    @TaskAction
    fun report() {
        val included = includedPaths.get().sorted()
        val text = buildString {
            appendLine("# focus report")
            appendLine("mode\t" + mode.get())
            appendLine("source\t" + source.get())
            appendLine("selectors\t" + selectors.get().ifEmpty { "<none>" })
            appendLine("requested\t" + requested.get().ifEmpty { "<none>" })
            appendLine("graphFile\t" + graphPath.get())
            appendLine("graphProjects\t" + graphSize.get())
            appendLine("includedProjects\t" + included.size)
            included.forEach { appendLine(it) }
        }
        val file = reportFile.get().asFile
        file.parentFile.mkdirs()
        file.writeText(text)
        logger.lifecycle(
            "focus: mode={} includedProjects={} (graph has {}) -> {}",
            mode.get(), included.size, graphSize.get(), file.absolutePath,
        )
    }
}

abstract class GraphValidateTask : DefaultTask() {
    @get:Input abstract val graphPath: Property<String>
    @get:org.gradle.api.tasks.Internal abstract val rootDir: org.gradle.api.file.DirectoryProperty

    @TaskAction
    fun validate() {
        val root = rootDir.get().asFile
        val graphFile = File(graphPath.get())
        val graph = GraphLoader.load(graphFile)
        graph.validate()
        val problems = ArrayList<String>()
        if (graph.serialize().trim() != graphFile.readText().trim()) {
            problems.add(
                "graph file is not in canonical form (column order, sorting or header drifted); " +
                    "run: python3 tools/generate_graph.py --features <n>"
            )
        }
        graph.nodes.forEach { node ->
            val dir = File(root, node.relativeDir)
            if (!dir.isDirectory) {
                problems.add(node.path + ": missing directory " + node.relativeDir)
                return@forEach
            }
            val buildFile = File(dir, "build.gradle.kts")
            if (!buildFile.isFile) {
                problems.add(node.path + ": missing build.gradle.kts in " + node.relativeDir)
                return@forEach
            }
            val body = buildFile.readLines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("//") }
            val pluginId = if (node.kind == ModuleKind.APP) {
                "dev.luisamartins.focus.android-app"
            } else {
                "dev.luisamartins.focus.kmp-module"
            }
            val expected = listOf("plugins {", "id(\"" + pluginId + "\")", "}")
            if (body != expected) {
                problems.add(
                    node.path + ": build.gradle.kts declares something beyond the shared module plugin, " +
                        "which is how graph/build-script drift starts: " + body
                )
            }
            val sourceRoot = if (node.kind == ModuleKind.APP) "src/main/kotlin" else "src/commonMain/kotlin"
            if (!File(dir, sourceRoot).isDirectory) {
                problems.add(node.path + ": missing " + sourceRoot)
            }
        }
        if (problems.isNotEmpty()) {
            throw org.gradle.api.GradleException(
                "graphValidate found " + problems.size + " problem(s):\n" + problems.joinToString("\n") { " - " + it }
            )
        }
        logger.lifecycle("graphValidate: {} projects checked, no drift between graph and working tree", graph.nodes.size)
    }
}
