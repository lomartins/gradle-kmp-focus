plugins {
    kotlin("jvm") version "2.5.0"
    application
}

dependencies {
    implementation("org.gradle:gradle-tooling-api:9.9.4")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.16")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("dev.luisamartins.focus.tooling.ProbeKt")
}
