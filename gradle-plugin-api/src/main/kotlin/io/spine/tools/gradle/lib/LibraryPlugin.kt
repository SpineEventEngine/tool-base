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

import com.google.errorprone.annotations.OverridingMethodsMustInvokeSuper
import io.spine.tools.gradle.DslSpec
import io.spine.tools.gradle.project.ProjectPlugin
import io.spine.tools.gradle.root.RootExtension
import io.spine.tools.gradle.root.RootPlugin
import io.spine.tools.gradle.root.rootExtension
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.apply

/**
 * The abstract base for Gradle plugins of libraries that need to
 * introduce custom extensions in [RootExtension].
 *
 * @param dslSpec If provided, describes the extension to be added to
 *   the [root extension][RootExtension] by the plugin.
 */
public abstract class LibraryPlugin<E : Any>(
    dslSpec: DslSpec<E>?
) : ProjectPlugin<E>(dslSpec) {

    /**
     * Returns [Project.rootExtension].
     */
    override val dslParent: ExtensionAware
        get() = project.rootExtension

    /**
     * Applies the plugin the [project].
     *
     * The [extension], if it is introduced by the plugin is available after
     * this function is called.
     *
     * The function forces applying the [RootPlugin] so that [RootExtension] is available.
     * Since [org.gradle.api.plugins.PluginManager.apply] does nothing
     * if a plugin is already applied, it is safe to perform the call
     * without any previous checks.
     */
    @OverridingMethodsMustInvokeSuper
    override fun apply(project: Project) {
        super.apply(project)
        project.apply<RootPlugin>()
        createExtension()
    }
}
