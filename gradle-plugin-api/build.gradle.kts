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

import io.spine.dependency.lib.Jackson
import io.spine.dependency.lib.Protobuf
import io.spine.gradle.testing.enableTestKitCoverage

plugins {
    module
}

// Credit coverage of the settings plugin executed in TestKit worker JVMs by
// `LibrarySettingsPluginSpec`. See `io.spine.gradle.testing.enableTestKitCoverage`.
enableTestKitCoverage()

/**
 * The project containing two stub plugins used by the tests of this module.
 */
val pluginTestFixturesProject = project(":gradle-plugin-api-test-fixtures")

dependencies {
    val rootPluginProject = project(":gradle-root-plugin")
    api(rootPluginProject)
    Protobuf.libs.forEach {
        api(it)?.because("""
            We need the `Message` interface for conversion of compilation settings that
            would be passed to Spine Compiler plugins.
            """.trimIndent()
        )
    }
    implementation(Jackson.DataFormat.yamlArtifact)

    testImplementation(project(":java-code"))?.because("We need `classpathElement()`.")
    testImplementation(project(":plugin-base"))
    testImplementation(project(":plugin-testlib"))
    testImplementation(pluginTestFixturesProject)
}

/**
 * This task copies the directory `build/pluginUnderTestMetadata/` from
 * the `pluginTestFixturesProject` project into the `build` directory of this project
 * so that `GradleRunner` used by `LibrarySettingsPluginSpec` test can pick up the metadata file.
 *
 * We do it in two steps:
 *  1. Copy the directory under the build, which is done by this task.
 *  2. Add the copied resources to the test resources by `processTestResources` task.
 *
 * Two steps make the copied resource directory more visible under the `build` directory.
 */
val copyPluginMetadata = tasks.register<Copy>("copyPluginMetadata") {
    val dirName = "pluginUnderTestMetadata"
    from(pluginTestFixturesProject.layout.buildDirectory.dir(dirName))
    into(layout.buildDirectory.dir(dirName))
    // Make sure we have the resource file ready.
    dependsOn(pluginTestFixturesProject.tasks.build)
}

/**
 * Make sure the test classpath contains the property file
 * from the `pluginUnderTestMetadata` directory copied by
 * the `copyPluginMetadata` task.
 */
tasks {
    processTestResources {
        from(copyPluginMetadata)
    }
    test {
        dependsOn(copyPluginMetadata)
    }
}
