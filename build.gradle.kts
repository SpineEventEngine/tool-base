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

@file:Suppress("RemoveRedundantQualifierName") // To prevent IDEA replacing FQN imports.

import io.spine.dependency.build.Dokka
import io.spine.gradle.publish.PublishingRepos
import io.spine.gradle.publish.spinePublishing
import io.spine.gradle.repo.standardToSpineSdk
import io.spine.gradle.report.coverage.KoverConfig
import io.spine.gradle.report.license.LicenseReporter
import io.spine.gradle.report.pom.PomGenerator

buildscript {
    standardSpineSdkRepositories()
    doForceVersions(configurations)
    configurations {
        all {
            resolutionStrategy {
                // The ToolBase plugins this build applies were built against older
                // versions of these artifacts than the ones this build declares.
                // Forcing the declared versions keeps `failOnVersionConflict()`
                // from failing the classpath. The forces of the Kotlin BOM and
                // Base annotations can go once `ToolBase.dogfoodingVersion` is
                // built with the same Kotlin and Base as this build.
                force(
                    io.spine.dependency.lib.Kotlin.bom,
                    io.spine.dependency.local.Base.annotations,
                    io.spine.dependency.local.Base.lib,
                    io.spine.dependency.local.Reflect.lib,
                    io.spine.dependency.local.Validation.java,
                    io.spine.dependency.lib.Protobuf.GradlePlugin.lib,
                )
            }
        }
    }
    dependencies {
        classpath(io.spine.dependency.local.ToolBase.jvmToolPlugins)
            ?.because("We need `artifactMeta` in `protobuf-tool-plugins`.")
        classpath(io.spine.dependency.local.ToolBase.protobufSetupPlugins)
            ?.because("We compile Protobuf code in the `tool-base` and `java-code` modules.")
    }
}

plugins {
    id("org.jetbrains.dokka")
    idea
    `project-report`
    `gradle-doctor`
}
KoverConfig.applyTo(rootProject)
PomGenerator.applyTo(project)
LicenseReporter.mergeAllReports(project)

spinePublishing {
    val customPublishing = arrayOf(
        "gradle-root-plugin",
        "intellij-platform",
        "intellij-platform-java",
        "jvm-tool-plugins",
        "protobuf-setup-plugins",
    )
    // `fixtures` carries Protobuf declarations for the tests of this repository
    // only. Publishing them would let downstream projects depend on types we
    // rename and delete as our own tests change.
    val notPublished = "fixtures"

    modules = productionModuleNames.toSet()
        .minus(customPublishing)
        .minus(notPublished)

    modulesWithCustomPublishing = customPublishing.toSet()

    destinations = with(PublishingRepos) {
        setOf(
            cloudArtifactRegistry,
            gitHub("tool-base")
        )
    }
    // This prefix does not apply to the modules of this project because they all belong
    // to the `io.spine.tools` group, and therefore `toolArtifactPrefix` applies instead.
    artifactPrefix = ""
    toolArtifactPrefix = "NONE"
}

allprojects {
    apply(plugin = Dokka.GradlePlugin.id)
    apply(from = "$rootDir/version.gradle.kts")
    group = "io.spine.tools"
    version = extra["versionToPublish"]!!

    repositories.standardToSpineSdk()
}

dependencies {
    productionModules.forEach {
        dokka(it)
    }
}
