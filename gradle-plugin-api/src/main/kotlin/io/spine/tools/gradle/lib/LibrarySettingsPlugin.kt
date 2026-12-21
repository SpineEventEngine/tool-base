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
import io.spine.tools.gradle.root.RootSettingsExtension
import io.spine.tools.gradle.root.SettingsPlugin
import io.spine.tools.gradle.root.hasRootExtension
import io.spine.tools.gradle.root.rootExtension
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.apply

/**
 * The abstract base for Gradle plugins of libraries that need to introduce
 * custom extensions in [RootSettingsExtension].
 *
 * @param E The type of the extension used by the plugin.
 *  If a derived plugin class does not use an extension please pass [Unit]
 *  as the generic argument, and `null` for the [dslSpec] property.
 *
 * @property dslSpec If provided, describes the extension to be added to
 *   the [root extension][io.spine.tools.gradle.root.RootExtension] by the plugin.
 */
public abstract class LibrarySettingsPlugin<E : Any>(
    private val dslSpec: DslSpec<E>?
) : Plugin<Settings> {

    /**
     * Verifies if the target [settings] have the [RootSettingsExtension] and if not,
     * applies [SettingsPlugin] so that the extension is created.
     */
    @OverridingMethodsMustInvokeSuper
    override fun apply(settings: Settings) {
        if (!settings.hasRootExtension) {
            settings.apply<SettingsPlugin>()
        }
        dslSpec?.findOrCreateIn(settings.rootExtension)
    }
}
