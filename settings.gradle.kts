dependencyResolutionManagement {
    // Use Maven Central as the default repository (where Gradle will download dependencies) in all subprojects.
    @Suppress("UnstableApiUsage")
    repositories {
        mavenCentral()
    }
}

pluginManagement {
    plugins {
        val kotlinVersion: String = providers.gradleProperty("kotlinVersion").get()
        kotlin("jvm") version kotlinVersion
    }
}

plugins {
    // Use the Foojay Toolchains plugin to automatically download JDKs required by subprojects.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "otuskotlin-marketplace-202608"

// includeBuild("lessons")
includeBuild("ok-marketplace-be")
includeBuild("ok-marketplace-other")
includeBuild("ok-marketplace-tests")
includeBuild("ok-marketplace-libs")