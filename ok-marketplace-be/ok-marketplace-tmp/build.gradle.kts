plugins {
    id("build-jvm")
    application
}

val catalogs = extensions.getByType(org.gradle.api.artifacts.VersionCatalogsExtension::class.java)
val libsCatalog = catalogs.named("libs")
val kotlinVersion: String = libsCatalog.findVersion("kotlin").get().requiredVersion

val resourcesFromLib = configurations.create("resourcesFromLib") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

application {
    mainClass.set("MainKt")
}

dependencies {
    implementation(libsCatalog.findLibrary("kotlinx-datetime").get())
    resourcesFromLib("ru.otus.otuskotlin.marketplace:ok-marketplace-dcompose:0.1.0:resources@zip")

    implementation(project(":ok-marketplace-api-log1"))
    implementation("ru.otus.otuskotlin.marketplace.libs:ok-marketplace-lib-logging-common")
    implementation("ru.otus.otuskotlin.marketplace.libs:ok-marketplace-lib-logging-logback")

    implementation(project(":ok-marketplace-common"))

    implementation(libs.coroutines.core)
}

tasks {
    val extractLibResources = register<Copy>("extractLibResources") {
        description = "Извлекаем ресурсы из zip"
        from(resourcesFromLib.incoming.files.elements.map {
            it.map { file -> zipTree(file) }
        })
        into(layout.buildDirectory.dir("dcompose"))
    }

    getByName("build") { dependsOn(extractLibResources) }
}

