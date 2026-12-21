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

import io.spine.tools.gradle.AbstractPlugin
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.ExtensionAware

/**
 * Adds [spineSettings][RootSettingsExtension] extension in the [Settings]
 * to which the plugin is applied.
 *
 * Before adding the extension, the plugin checks for the present of the extension.
 * So, applying the plugin more than once has no effect.
 */
public class SettingsPlugin : AbstractPlugin<Settings, RootSettingsExtension>(
    RootSettingsExtension.dslSpec
) {
    /**
     * Returns [target].
     */
    override val dslParent: ExtensionAware
        get() = target

    @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
    override fun apply(settings: Settings) {
        super.apply(settings)
        createExtension()
    }

    public companion object {

        /**
         * The ID of the plugin.
         */
        public const val ID: String = "io.spine.settings"
    }
}
