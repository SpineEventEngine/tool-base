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

@file:Suppress("unused") // Used via publication settings.

package io.spine.tools.gradle.lib.given

import io.spine.tools.gradle.DslSpec
import io.spine.tools.gradle.lib.LibraryPlugin
import io.spine.tools.gradle.root.hasRootExtension
import io.spine.tools.gradle.root.rootExtension
import org.gradle.api.Project
import org.gradle.api.provider.Property

class StubPlugin : LibraryPlugin<StubExtension>(
    DslSpec(StubExtension.NAME, StubExtension::class)
) {
    fun project() = project
    fun hasRootExtension(project: Project) = project.hasRootExtension
    fun rootExtension(project: Project) = project.rootExtension
}

abstract class StubExtension {
    abstract val property: Property<String>

    companion object {
        const val NAME = "stubExtension"
    }
}

class AnotherStubPlugin : LibraryPlugin<Unit>(null)
