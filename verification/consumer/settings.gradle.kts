pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        maven {
            name = "focusStaging"
            url = uri(providers.gradleProperty("stagingRepo").get())
        }
        mavenCentral()
    }
}

rootProject.name = "focus-consumer"
