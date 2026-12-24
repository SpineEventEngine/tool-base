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

package io.spine.tools.gradle.lib

import org.gradle.api.provider.Property

/**
 * The base class for the options of a Gradle plugin that adds dependencies to a project.
 *
 * It gives all such plugins the same option for turning this off:
 *
 * ```kotlin
 * spine {
 *     myLibrary {
 *         addDependencies = false
 *     }
 * }
 * ```
 *
 * Make the class of the options abstract, and let Gradle create its instance. Gradle implements
 * the abstract properties when it does so:
 *
 * ```kotlin
 * public abstract class MyLibraryExtension : DependencyOptions() {
 *     public abstract val useTestLib: Property<Boolean>
 * }
 * ```
 *
 * Gradle creates the extension described by a [DslSpec][io.spine.tools.gradle.DslSpec].
 * If the options are nested in another extension, declare them there as an abstract property
 * annotated with [Nested][org.gradle.api.tasks.Nested].
 *
 * @see io.spine.tools.gradle.lib.addDependencies
 */
public abstract class DependencyOptions {

    /**
     * Tells if the plugin should add its dependencies to the code and the tests of the project.
     *
     * If `true`, the plugin adds only the dependencies that the project does not declare itself.
     *
     * If `false`, the plugin adds none of them. The dependencies declared by the project
     * are not affected.
     *
     * The option concerns only the plugin to which it belongs. Other plugins, including those
     * applied by this one, have their own options. The dependencies of the build tools,
     * such as the plugins of the Spine Compiler, are added regardless of this option.
     *
     * The default value is `true`.
     */
    public abstract val addDependencies: Property<Boolean>

    init {
        @Suppress("LeakingThis") // Gradle generates the property, which is available here.
        addDependencies.convention(true)
    }
}
