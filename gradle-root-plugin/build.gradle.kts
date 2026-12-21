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

import io.spine.gradle.isSnapshot
import io.spine.gradle.testing.enableTestKitCoverage

plugins {
    module
    `java-test-fixtures`
    `kotlin-dsl`
    `plugin-publish`
    `write-manifest`
}

// Credit coverage of the settings plugin executed in TestKit worker JVMs by
// `SettingsPluginSpec`. See `io.spine.gradle.testing.enableTestKitCoverage`.
enableTestKitCoverage()

// As defined in `versions.gradle.kts`.
val versionToPublish = extra["versionToPublish"] as String

publishing.publications.withType<MavenPublication>().all {
    groupId = "io.spine.tools"
    // It's plural because there are two plugins in the JAR.
    artifactId = "root-gradle-plugins"
    version = versionToPublish
}

// The Gradle Plugin Portal already has the plugins of this module at `2.0.0-M1`.
// The first run that published the version uploaded them, and then failed for the other
// plugin modules. The version is published anew, and the Portal rejects a second upload
// of a version, so this module skips it. Remove this once the version moves on.
val alreadyAtPortal = versionToPublish == "2.0.0-M1"

// Do not publish to Gradle Plugin Portal snapshot versions.
// It is prohibited by their policy: https://plugins.gradle.org/docs/publish-plugin
val publishPlugins = tasks.getByName("publishPlugins") {
    enabled = !versionToPublish.isSnapshot() && !alreadyAtPortal
}

tasks.getByName("publish") {
    dependsOn(publishPlugins)
}

gradlePlugin {
    website.set("https://spine.io/")
    vcsUrl.set("https://github.com/SpineEventEngine/tool-base.git")
    plugins {
        val pluginPackage = "io.spine.tools.gradle.root"
        val projectPluginTags = listOf(
            "spine",
            "ddd",
            "cqrs",
            "event-sourcing",
            "code-generation",
            "codegen",
            "kotlin",
            "java"
        )

        create("spineRootPlugin") {
            // Make sure it matches the value of the property `SpinePlugin.Companion.ID`.
            id = "io.spine.root"
            implementationClass = "$pluginPackage.RootPlugin"
            displayName = "Spine Root Extension Plugin"
            description = "Adds the extension called `spine` in a project based on" +
                    " the SpineEventEngine SDK." +
                    " The extension will be used by the SDK components for adding own extensions."
            tags.set(projectPluginTags)
        }

        create("spineSettingsPlugin") {
            // Make sure it matches the value of the property `SpineSettingsPlugin.Companion.ID`.
            id = "io.spine.settings"
            implementationClass = "$pluginPackage.SettingsPlugin"
            displayName = "Spine Settings Plugin"
            description = "Adds the extension called `spineSettings` to" +
                    " the settings of a project based on the SpineEventEngine SDK." +
                    " The extension will be used by the SDK components for adding own extensions."
            tags.set(projectPluginTags + "settings")
        }
    }
}

dependencies {
    compileOnlyApi(gradleApi())
    compileOnlyApi(gradleKotlinDsl())

    api(project(":plugin-base"))

    // Expose the below dependencies as `testFixturesApi` so that plugins
    // that extend root project extension and settings can use them for their testing.
    arrayOf(
        gradleTestKit(),
        gradleKotlinDsl(),
        project(":plugin-base"),
        project(":plugin-testlib")
    ).forEach {
        testFixturesApi(it)
    }
}
