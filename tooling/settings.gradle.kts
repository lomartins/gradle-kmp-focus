pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven {
            name = "gradleLibsReleases"
            url = uri("https://repo.gradle.org/gradle/libs-releases")
            content { includeGroup("org.gradle") }
        }
    }
}

rootProject.name = "focus-tooling-probe"
