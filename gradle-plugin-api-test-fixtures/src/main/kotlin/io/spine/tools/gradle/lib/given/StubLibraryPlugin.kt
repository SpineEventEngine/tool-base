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

package io.spine.tools.gradle.lib.given

import io.spine.tools.gradle.DslSpec
import io.spine.tools.gradle.lib.DependencyOptions
import io.spine.tools.gradle.lib.LibraryPlugin
import io.spine.tools.gradle.lib.addDependencies
import io.spine.tools.gradle.lib.addDependencyIfMissing
import io.spine.tools.gradle.lib.spineExtension
import io.spine.tools.meta.MavenArtifact
import org.gradle.api.Project
import org.gradle.api.tasks.Nested

/**
 * A plugin that adds dependencies on the artifacts of [StubLibrary] to a project.
 */
class StubLibraryPlugin : LibraryPlugin<StubLibraryExtension>(
    DslSpec(StubLibraryExtension.NAME, StubLibraryExtension::class)
) {
    override fun apply(project: Project) {
        super.apply(project)
        project.addDependencies(project.spineExtension<StubLibraryExtension>()) {
            addDependencyIfMissing(StubLibrary.runtime, "implementation")
            addDependencyIfMissing(StubLibrary.testLib, "testImplementation")
        }
    }
}

/**
 * The artifacts of the library to which [StubLibraryPlugin] belongs.
 *
 * They do not exist, so the tests must not resolve them.
 */
object StubLibrary {
    val runtime = MavenArtifact.withCoordinates("com.example.stub:stub-runtime:3.0.0")
    val testLib = MavenArtifact.withCoordinates("com.example.stub:stub-testlib:3.0.0")
}

/**
 * The options of [StubLibraryPlugin].
 */
abstract class StubLibraryExtension : DependencyOptions() {

    /**
     * Shows that the options work as a nested object too.
     */
    @get:Nested
    abstract val nested: StubNestedOptions

    companion object {
        const val NAME = "stubLibrary"
    }
}

/**
 * The options nested in [StubLibraryExtension].
 */
abstract class StubNestedOptions : DependencyOptions()
