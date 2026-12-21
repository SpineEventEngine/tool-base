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

package io.spine.tools.gradle.root

import io.spine.tools.gradle.DslSpec
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.tasks.Nested

/**
 * The extension added to [Settings][org.gradle.api.initialization.Settings] of
 * a Gradle project by [SettingsPlugin].
 */
public abstract class RootSettingsExtension : ExtensionAware {

    /**
     * Allows specifying versions of dependencies that are automatically
     * added by the Gradle plugins of Spine SDK.
     */
    @get:Nested
    public abstract val versions: Versions

    /**
     * Allows configuring versions via the action block.
     */
    public fun versions(action: Versions.() -> Unit) {
        action(versions)
    }

    public companion object {

        /**
         * The name of the settings extension.
         */
        public const val NAME: String = "spineSettings"

        /**
         * Describes that [RootSettingsExtension] goes with the [NAME]
         * in the [Settings][org.gradle.api.initialization.Settings] DSL.
         */
        public val dslSpec: DslSpec<RootSettingsExtension> by lazy {
            DslSpec(NAME, RootSettingsExtension::class)
        }
    }
}
