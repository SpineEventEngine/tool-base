/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

import io.spine.dependency.boms.BomsPlugin
import io.spine.dependency.build.CheckerFramework
import io.spine.dependency.build.ErrorProne
import io.spine.dependency.build.FindBugs
import io.spine.dependency.kotlinx.AtomicFu
import io.spine.dependency.kotlinx.Coroutines
import io.spine.dependency.lib.GrpcKotlin
import io.spine.dependency.lib.Kotlin
import io.spine.dependency.local.Base
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Reflect
import io.spine.dependency.local.Validation
import io.spine.dependency.test.JUnit
import io.spine.gradle.checkstyle.CheckStyleConfig
import io.spine.gradle.github.pages.publishApiDocs
import io.spine.gradle.javac.configureErrorProne
import io.spine.gradle.javac.configureJavac
import io.spine.gradle.javadoc.JavadocConfig
import io.spine.gradle.kotlin.setFreeCompilerArgs
import io.spine.gradle.publish.IncrementGuard
import io.spine.gradle.report.license.LicenseReporter
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension

plugins {
    `java-library`
    kotlin("jvm")
    id("module-testing")
    id("net.ltgt.errorprone")
    id("pmd-settings")
    id("detekt-code-analysis")
    id("write-manifest")
    id("dokka-setup")
    `project-report`
    id("org.jetbrains.kotlinx.kover")
}
apply<BomsPlugin>()
apply<IncrementGuard>()

CheckStyleConfig.applyTo(project)
JavadocConfig.applyTo(project)
LicenseReporter.generateReportIn(project)

project.run {
    forceConfigurations()
    addDependencies()

    configureJava()
    configureKotlin()

    val generatedDir = "$projectDir/generated"

    applyGeneratedDirectories(generatedDir)
    configureTests()

    configureApiDocs()
    configureTaskDependencies()
    checkPluginTags()

    tasks.clean.configure {
        delete(generatedDir)
    }
}

typealias Module = Project

fun Module.addDependencies() {
    dependencies {
        errorprone(ErrorProne.core)

        compileOnlyApi(FindBugs.annotations)
        compileOnlyApi(CheckerFramework.annotations)
        ErrorProne.annotations.forEach { compileOnlyApi(it) }
    }
}

fun Module.forceConfigurations() {
    configurations.run {
        forceVersions()
        excludeProtobufLite()
        all {
            resolutionStrategy {
                force(
                    JUnit.bom,
                    Kotlin.bom,
                    Coroutines.bom,
                    AtomicFu.lib,
                    Base.lib,
                    Base.annotations,
                    Reflect.lib,
                    Logging.lib,
                    Logging.libJvm,
                    Validation.runtime,
                    GrpcKotlin.ProtocPlugin.artifact,
                )
            }
        }
    }
}

fun Module.configureJava() {
    java {
        toolchain.languageVersion.set(BuildSettings.javaVersion)
    }
    tasks {
        withType<JavaCompile>().configureEach {
            configureJavac()
            configureErrorProne()
        }
    }
}

fun Module.configureKotlin() {
    kotlin {
        explicitApi()
        compilerOptions {
            jvmTarget.set(BuildSettings.jvmTarget)
            setFreeCompilerArgs()
        }
    }
}

fun Module.configureTests() {
    tasks {
        test.configure {
            // See https://github.com/gradle/gradle/issues/18647.
            jvmArgs(
                "--add-opens", "java.base/java.lang=ALL-UNNAMED",
                "--add-opens", "java.base/java.util=ALL-UNNAMED"
            )
        }
    }
}

/**
 * Applies the plugin that registers the `publishApiDocs` task of this module.
 *
 * The `publish-api-docs.yml` workflow runs the task through `publishAllApiDocs` of
 * the root project, which depends on it for the published modules only. It is not
 * a part of `publish`.
 */
fun Module.configureApiDocs() {
    publishApiDocs {
        rootFolder.set(rootDir)
    }
}

/**
 * Adds directories with the generated source code to source sets of the project.
 *
 * Generated Kotlin sources are intentionally not added here: the
 * `io.spine.generated-sources` plugin registers them under the Kotlin Gradle plugin's
 * dedicated `generatedKotlin` source set, keeping them out of the plain `kotlin` set
 * so that build tooling and IDEs can tell them apart from hand-written code.
 *
 * @param generatedDir The name of the root directory with the generated code
 */
fun Module.applyGeneratedDirectories(generatedDir: String) {
    val generatedMain = "$generatedDir/main"
    val generatedJava = "$generatedMain/java"
    val generatedGrpc = "$generatedMain/grpc"

    val generatedTest = "$generatedDir/test"
    val generatedTestJava = "$generatedTest/java"
    val generatedTestGrpc = "$generatedTest/grpc"

    sourceSets {
        main {
            java.srcDirs(
                generatedJava,
                generatedGrpc,
            )
        }
        test {
            java.srcDirs(
                generatedTestJava,
                generatedTestGrpc,
            )
        }
    }
}

/**
 * Makes `check` fail if a Gradle plugin of this module declares a tag which
 * the Gradle Plugin Portal rejects.
 *
 * The Portal checks the tags only when a version is uploaded, and the plugin modules
 * skip the upload of a snapshot. So a rejected tag would show itself only in the first
 * milestone or release, after the version has reached the Maven repositories, as it did
 * for `2.0.0-M1`. The response of the Portal named the tags it forbids.
 *
 * Does nothing for a module that publishes no plugin to the Portal.
 */
fun Module.checkPluginTags() {
    val forbidden = setOf("gradle", "plugin")
    pluginManager.withPlugin("com.gradle.plugin-publish") {
        val declarations = the<GradlePluginDevelopmentExtension>().plugins
        val tags = provider {
            declarations.associate { it.id to it.tags.get().toSortedSet() }
        }
        val checkPluginTags = tasks.register("checkPluginTags") {
            group = "verification"
            description = "Verifies that the plugins have no tag the Plugin Portal rejects."
            inputs.property("tags", tags)
            doLast {
                val rejected = tags.get()
                    .mapValues { (_, declared) -> declared.intersect(forbidden) }
                    .filterValues { it.isNotEmpty() }
                if (rejected.isNotEmpty()) {
                    val found = rejected.entries.joinToString { (id, declared) ->
                        "`$id`: ${declared.joinToString { "`$it`" }}"
                    }
                    throw GradleException(
                        "The Gradle Plugin Portal rejects the tags" +
                                " ${forbidden.joinToString { "`$it`" }}, and tells so only when" +
                                " a version is uploaded. Remove them from the plugins: $found."
                    )
                }
            }
        }
        tasks.named("check") { dependsOn(checkPluginTags) }
    }
}
