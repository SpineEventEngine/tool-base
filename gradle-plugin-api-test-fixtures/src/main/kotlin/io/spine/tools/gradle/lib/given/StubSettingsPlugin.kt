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

@file:Suppress("unused")

package io.spine.tools.gradle.lib.given

import io.spine.tools.gradle.DslSpec
import io.spine.tools.gradle.lib.LibrarySettingsPlugin
import org.gradle.api.provider.Property

abstract class StubSettingExtension {
    abstract val name: Property<String>

    companion object {
        const val NAME = "nameHolder"
    }
}

class StubSettingsPlugin : LibrarySettingsPlugin<StubSettingExtension>(
    DslSpec(StubSettingExtension.NAME, StubSettingExtension::class)
) {
    init {
        System.err.println(" %%%% Initializing the plugin `${this.javaClass.simpleName}`. %%%% ")
    }
}

/**
 * A stub settings plugin that passes no [DslSpec] (`null`).
 *
 * Applying it after another settings plugin exercises both the already-present
 * root extension path and the `dslSpec == null` path of
 * [LibrarySettingsPlugin.apply][LibrarySettingsPlugin].
 */
class NullDslSettingsPlugin : LibrarySettingsPlugin<Unit>(null)
