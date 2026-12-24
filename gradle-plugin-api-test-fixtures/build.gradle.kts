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

import io.spine.gradle.report.license.LicenseReporter

plugins {
    `maven-publish`
    `java-gradle-plugin`
    `kotlin-dsl`
    `project-report`
}
LicenseReporter.generateReportIn(project)

dependencies {
    implementation(project(":gradle-plugin-api"))
}

gradlePlugin {
    plugins {
        val packageName = "io.spine.tools.gradle.lib.given"
        create("stubPlugin") {
            id = "io.spine.test.stub"
            implementationClass = "$packageName.StubPlugin"
        }
        create("anotherStubPlugin") {
            id = "io.spine.test.another-stub"
            implementationClass = "$packageName.AnotherStubPlugin"
        }
        create("stubLibraryPlugin") {
            id = "io.spine.test.stub-library"
            implementationClass = "$packageName.StubLibraryPlugin"
        }
        create("stubSettingPlugin") {
            id = "io.spine.test.settings"
            implementationClass = "$packageName.StubSettingsPlugin"
        }
        create("nullDslSettingsPlugin") {
            id = "io.spine.test.settings-no-dsl"
            implementationClass = "$packageName.NullDslSettingsPlugin"
        }
    }
}

publishing {
    // Do nothing. We do not publish these test fixtures.
}
