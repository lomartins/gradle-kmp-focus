package dev.luisamartins.focus.module

import com.android.build.api.dsl.ApplicationExtension
import dev.luisamartins.focus.graph.DependencyScope
import dev.luisamartins.focus.graph.FocusInput
import dev.luisamartins.focus.graph.GraphLoader
import dev.luisamartins.focus.graph.ModuleKind
import dev.luisamartins.focus.graph.ProjectNode
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * A standalone Android application that consumes the very same feature modules as the JVM and JS
 * samples, with the same dependency edges taken from the same graph entry. It is a plain
 * `com.android.application` module, not a multiplatform one, which is exactly how a real app
 * module sits on top of a multiplatform codebase.
 */
class AndroidAppPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val graphOverride = project.providers.gradleProperty(FocusInput.GRAPH_PROPERTY).orNull
        val graphFile = GraphLoader.graphFile(project.rootDir, graphOverride)
        val node: ProjectNode = GraphLoader.load(graphFile).byPath[project.path]
            ?: error(
                "focus: project " + project.path + " applies dev.luisamartins.focus.android-app but is " +
                    "not declared in " + graphFile.absolutePath
            )
        require(node.kind == ModuleKind.APP) {
            "focus: " + project.path + " must be declared with kind=app, found " + node.kind.id
        }

        project.group = KmpModulePlugin.GROUP
        project.version = project.providers.gradleProperty("focus.version")
            .getOrElse(KmpModulePlugin.VERSION)

        // AGP 9 has built-in Kotlin support: applying org.jetbrains.kotlin.android on top of it is
        // rejected by AGP itself (see https://kotl.in/gradle/agp-built-in-kotlin).
        project.plugins.apply("com.android.application")

        project.extensions.configure(ApplicationExtension::class.java) {
            namespace = APPLICATION_ID
            compileSdk = AndroidConventions.COMPILE_SDK
            defaultConfig {
                applicationId = APPLICATION_ID
                minSdk = AndroidConventions.MIN_SDK
                targetSdk = AndroidConventions.COMPILE_SDK
                versionCode = 1
                versionName = KmpModulePlugin.VERSION
            }
            buildTypes {
                getByName("debug") {
                    isMinifyEnabled = false
                }
                getByName("release") {
                    isMinifyEnabled = false
                }
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
        }

        project.dependencies.apply {
            node.edges.forEach { edge ->
                val configuration = when (edge.scope) {
                    DependencyScope.API -> "api"
                    DependencyScope.IMPLEMENTATION -> "implementation"
                    DependencyScope.TEST_IMPLEMENTATION -> "testImplementation"
                }
                add(configuration, project.project(edge.target))
            }
        }
    }

    internal companion object {
        const val APPLICATION_ID: String = "dev.luisamartins.focus.sample"
    }
}
