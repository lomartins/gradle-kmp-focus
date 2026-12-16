package dev.luisamartins.focus.module

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import dev.luisamartins.focus.graph.ProjectNode
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Adds the Android target of a multiplatform module through Google's dedicated
 * `com.android.kotlin.multiplatform.library` plugin (the plugin Kotlin 2.3+ points at; the old
 * `androidTarget` route on `com.android.library` is deprecated).
 *
 * The Android target is configured from the same graph entry as every other target, so an Android
 * module declares nothing extra in its own build script.
 */
internal object AndroidKmpSupport {

    fun configure(project: Project, node: ProjectNode, kotlin: KotlinMultiplatformExtension) {
        project.plugins.apply("com.android.kotlin.multiplatform.library")
        val androidLibrary = (kotlin as ExtensionAware).extensions
            .getByName("androidLibrary") as KotlinMultiplatformAndroidLibraryTarget
        androidLibrary.namespace = AndroidConventions.namespace(node)
        androidLibrary.compileSdk = AndroidConventions.COMPILE_SDK
        androidLibrary.minSdk = AndroidConventions.MIN_SDK
    }
}

internal object AndroidConventions {
    const val COMPILE_SDK: Int = 36
    const val MIN_SDK: Int = 24

    /**
     * Derived from the project path, which the graph guarantees to be unique, so two modules can
     * never collide in the manifest merger (`:platform` and `:platform-core` would collide if the
     * namespace were built from feature + kind).
     */
    fun namespace(node: ProjectNode): String =
        KmpModulePlugin.GROUP + "." + node.path.removePrefix(":").replace("-", "")
}
