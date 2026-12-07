package ru.otus.otuskotlin.marketplace.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.repositories
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

@Suppress("unused")
internal class BuildPluginJvm : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
//        pluginManager.apply(KotlinPlatformJvmPlugin::class.java)
        group = rootProject.group
        version = rootProject.version

        // Фиксируем JVM toolchain, чтобы сборка не зависела от JDK, на котором запущен Gradle.
        // Иначе модули на build-jvm компилируются под JDK демона (например, 25),
        // а модули на build-kmp — под 21, и зависимости между ними не резолвятся.
        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val jvmLanguage = libs.findVersion("jvm-language").get().requiredVersion
        val jvmCompiler = libs.findVersion("jvm-compiler").get().requiredVersion

        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain {
                languageVersion.set(JavaLanguageVersion.of(jvmLanguage.toInt()))
            }
            compilerOptions {
                jvmTarget.set(JvmTarget.valueOf("JVM_$jvmCompiler"))
            }
        }

        tasks.withType(JavaCompile::class.java) {
            sourceCompatibility = jvmLanguage
            targetCompatibility = jvmCompiler
        }

        repositories {
            mavenCentral()
        }
    }
}
