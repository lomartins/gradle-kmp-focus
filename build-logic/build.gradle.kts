plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    google()
    gradlePluginPortal()
}

// Overridable so scripts/version_matrix.sh can smoke other Kotlin Gradle plugin versions:
//   ./gradlew -Pfocus.kgpVersion=2.4.21 ...
val kgpVersion: String = providers.gradleProperty("focus.kgpVersion").getOrElse("2.5.0")
val agpVersion: String = providers.gradleProperty("focus.agpVersion").getOrElse("9.4.1")

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:$kgpVersion")
    implementation("com.android.tools.build:gradle:$agpVersion")
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// No jvmToolchain here on purpose: build-logic compiles against whatever JVM runs the Gradle
// daemon (17+), so the plugin jar never forces a toolchain download just to read `settings`.

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging { events("passed", "failed", "skipped") }
}

gradlePlugin {
    plugins {
        create("focusAndroidApp") {
            id = "dev.luisamartins.focus.android-app"
            implementationClass = "dev.luisamartins.focus.module.AndroidAppPlugin"
        }
        create("focusSettings") {
            id = "dev.luisamartins.focus.settings"
            implementationClass = "dev.luisamartins.focus.settings.FocusSettingsPlugin"
        }
        create("focusRoot") {
            id = "dev.luisamartins.focus.root"
            implementationClass = "dev.luisamartins.focus.root.FocusRootPlugin"
        }
        create("focusKmpModule") {
            id = "dev.luisamartins.focus.kmp-module"
            implementationClass = "dev.luisamartins.focus.module.KmpModulePlugin"
        }
    }
}
