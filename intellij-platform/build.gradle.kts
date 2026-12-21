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

import io.spine.dependency.lib.IntelliJ
import io.spine.dependency.lib.Kotlin
import io.spine.gradle.report.license.LicenseReporter
import io.spine.gradle.shade.declareUnshadedDependencies
import io.spine.gradle.shade.shadeOnlyJetBrainsArtifacts

plugins {
    `uber-jar-module`
}
LicenseReporter.generateReportIn(project)

description = "Core IntelliJ Platform services and language-neutral utils"

tasks.shadowJar {
    shadeOnlyJetBrainsArtifacts()
}

publishing {
    publications.named<MavenPublication>("fatJar") {
        declareUnshadedDependencies(project)
    }
}

dependencies {
    IntelliJ.Platform.run {
        arrayOf(
            core,
            util,
            coreImpl,
            codeStyle
        ).forEach { api(it) }
    }

    @Suppress("DEPRECATION") // `Kotlin.stdLibJdk8` required by IntelliJ Platform.
    Kotlin.run {
        arrayOf(
            reflect,
            stdLibJdk8,
        ).forEach {
            api("$it:$runtimeVersion")
        }
    }
}
