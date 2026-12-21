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

package io.spine.tools.gradle.project

import com.google.errorprone.annotations.OverridingMethodsMustInvokeSuper
import io.spine.tools.gradle.AbstractPlugin
import io.spine.tools.gradle.DslSpec
import org.gradle.api.Project

/**
 * The abstract base for Gradle project plugins.
 *
 * @param E The type of the extension used by the plugin.
 *  If a derived plugin class does not use an extension please pass [Unit]
 *  as the generic argument, and `null` for  the [dslSpec] property.
 *
 * @param dslSpec The specification of the DSL extension added by the plugin, or `null`
 *   if the plugin does not extend the project or its extensions.
 */
public abstract class ProjectPlugin<E : Any>(
    dslSpec: DslSpec<E>?
) : AbstractPlugin<Project, E>(dslSpec) {

    /**
     * The project to which this plugin is [applied][apply].
     */
    protected val project: Project
        get() = target

    /**
     * Overrides to rename the parameter.
     */
    @OverridingMethodsMustInvokeSuper
    @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
    override fun apply(project: Project) {
        super.apply(project)
    }
}
