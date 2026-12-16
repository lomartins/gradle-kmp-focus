plugins {
    kotlin("multiplatform") version "2.5.0"
}

// A deliberately external consumer: it knows nothing about the producer build and resolves the
// published Gradle Module Metadata from a local file repository only.
val coordinates: String = providers.gradleProperty("coordinates").get()

kotlin {
    jvmToolchain(21)
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(coordinates)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
