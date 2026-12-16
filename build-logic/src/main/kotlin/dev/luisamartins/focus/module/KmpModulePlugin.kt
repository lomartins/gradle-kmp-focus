package dev.luisamartins.focus.module

import dev.luisamartins.focus.graph.DependencyScope
import dev.luisamartins.focus.graph.FocusInput
import dev.luisamartins.focus.graph.GraphLoader
import dev.luisamartins.focus.graph.ModuleKind
import dev.luisamartins.focus.graph.Platform
import dev.luisamartins.focus.graph.ProjectNode
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * The only plugin a generated module applies. Targets and dependencies come from the shared graph,
 * never from the module's own build script, so `settings` filtering and dependency declaration can
 * never drift apart.
 */
class KmpModulePlugin : Plugin<Project> {

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    override fun apply(project: Project) {
        val graphOverride = project.providers.gradleProperty(FocusInput.GRAPH_PROPERTY).orNull
        val graphFile = GraphLoader.graphFile(project.rootDir, graphOverride)
        val graph = GraphLoader.load(graphFile)
        val node: ProjectNode = graph.byPath[project.path]
            ?: error(
                "focus: project " + project.path + " applies dev.luisamartins.focus.kmp-module but is not " +
                    "declared in " + graphFile.absolutePath
            )

        project.group = GROUP
        project.version = project.providers.gradleProperty("focus.version").getOrElse(VERSION)

        project.plugins.apply("org.jetbrains.kotlin.multiplatform")
        project.plugins.apply("maven-publish")

        val kotlin = project.extensions.getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvmToolchain(JVM_TOOLCHAIN)

        if (Platform.JVM in node.platforms) {
            if (node.kind == ModuleKind.SAMPLE) {
                val mainClassName = samplePackage(node) + ".MainKt"
                kotlin.jvm {
                    mainRun { mainClass.set(mainClassName) }
                }
            } else {
                kotlin.jvm()
            }
        }
        if (Platform.JS in node.platforms) {
            kotlin.js {
                nodejs()
                if (node.kind == ModuleKind.SAMPLE) binaries.executable() else binaries.library()
            }
        }
        if (Platform.ANDROID in node.platforms) {
            AndroidKmpSupport.configure(project, node, kotlin)
        }

        val mainEdges = node.edges.filter { it.scope != DependencyScope.TEST_IMPLEMENTATION }
        if (mainEdges.isNotEmpty()) {
            kotlin.sourceSets.named("commonMain").configure {
                dependencies {
                    mainEdges.forEach { edge ->
                        val dependency = project.project(edge.target)
                        when (edge.scope) {
                            DependencyScope.API -> api(dependency)
                            DependencyScope.IMPLEMENTATION -> implementation(dependency)
                            DependencyScope.TEST_IMPLEMENTATION -> Unit
                        }
                    }
                }
            }
        }

        val testEdges = node.edges.filter { it.scope == DependencyScope.TEST_IMPLEMENTATION }
        if (node.kind == ModuleKind.TEST || testEdges.isNotEmpty()) {
            kotlin.sourceSets.named("commonTest").configure {
                dependencies {
                    implementation(kotlin("test"))
                    testEdges.forEach { edge -> implementation(project.project(edge.target)) }
                }
            }
        }

        configurePublishing(project, node)
    }

    private fun configurePublishing(project: Project, node: ProjectNode) {
        val staging = project.providers.gradleProperty(STAGING_PROPERTY).orNull
        val stagingDir = if (staging != null) {
            project.rootProject.layout.projectDirectory.dir(staging)
        } else {
            project.rootProject.layout.buildDirectory.dir("local-repo").get()
        }
        project.extensions.configure(PublishingExtension::class.java) {
            repositories.maven {
                name = "localStaging"
                setUrl(stagingDir.asFile.toURI())
            }
            publications.withType(MavenPublication::class.java).configureEach {
                pom {
                    name.set(node.path.removePrefix(":"))
                    description.set(
                        "gradle-kmp-focus demo module " + node.path + " (kind=" + node.kind.id + ")"
                    )
                    licenses {
                        license {
                            name.set("MIT")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }
                }
            }
        }
    }

    internal companion object {
        const val GROUP: String = "dev.luisamartins.focus"
        const val VERSION: String = "0.1.0"
        const val JVM_TOOLCHAIN: Int = 21
        const val STAGING_PROPERTY: String = "focus.stagingDir"

        fun samplePackage(node: ProjectNode): String =
            GROUP + "." + node.feature.replace("-", "") + "." + node.kind.id
    }
}
