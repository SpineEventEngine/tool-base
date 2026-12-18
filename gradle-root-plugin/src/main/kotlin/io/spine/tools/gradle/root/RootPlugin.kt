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

@file:Suppress("UnstableApiUsage") // We need to use unstable settings API.

package io.spine.tools.gradle.root

import io.spine.tools.gradle.DslSpec
import io.spine.tools.gradle.applyStandard
import io.spine.tools.gradle.project.ProjectPlugin
import io.spine.tools.gradle.root.RootExtension.Companion.NAME
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.initialization.resolve.RepositoriesMode
import org.gradle.api.internal.GradleInternal
import org.gradle.api.internal.SettingsInternal
import org.gradle.api.plugins.ExtensionAware

/**
 * Creates [RootExtension] in a project, if it is not already present.
 *
 * The extension is used by Gradle plugins of libraries that extend
 * the [root extension][RootExtension] with custom configuration DSL.
 *
 * The plugin also applies repositories [standard for Spine SDK][applyStandard]
 * to the project IFF `dependencyResolutionManagement.repositoriesMode` property set
 * in `settings.gradle.kts` to [RepositoriesMode.PREFER_PROJECT] or assumed such.
 */
public class RootPlugin :
    ProjectPlugin<RootExtension>(DslSpec(NAME, RootExtension::class)) {

    /**
     * Obtains the [project] to which the plugin is applied.
     */
    override val dslParent: ExtensionAware
        get() = project

    /**
     * Obtains the directory which serves as the root for all the Spine plugins.
     *
     * Conventionally, the path to this directory is `$projectDir/build/spine`.
     */
    public val workingDirectory: Directory by lazy {
        project.rootWorkingDir
    }

    /**
     * Applies the plugin to the given [project].
     */
    override fun apply(project: Project) {
        super.apply(project)
        createExtension()
        project.tryApplyStandardRepositories()
        check(extension != null) {
            "The extension of the `${this::class.simpleName}` has not been created."
        }
    }

    public companion object {

        /**
         * The ID of the plugin.
         */
        public const val ID: String = "io.spine.root"
    }
}

/**
 * Attempts to apply repositories [standard for Spine SDK][applyStandard] to the project
 * by inspecting the `dependencyResolutionManagement.repositoriesMode` value set
 * in `settings.gradle.kts`.
 *
 * If the value set explicitly or assumed as [RepositoriesMode.PREFER_PROJECT],
 * the repositories are applied.
 */
private fun Project.tryApplyStandardRepositories() {
    val settings = project.settings
    if (settings == null) {
        repositories.applyStandard()
        return
    }
    val mode = settings.dependencyResolutionManagement.repositoriesMode.get()
    if (mode == RepositoriesMode.PREFER_PROJECT) {
        repositories.applyStandard()
    }
}

/**
 * Obtains the `settings` instance of the project.
 *
 * This is a hackaround from [this GitHub issue](https://github.com/gradle/gradle/issues/27260)
 * which requests the `settings` to be available via public Gradle API.
 */
private val Project.settings: SettingsInternal?
    get() = try {
        (project.gradle as GradleInternal).settings
    } catch (_: IllegalStateException) {
        null
    }
