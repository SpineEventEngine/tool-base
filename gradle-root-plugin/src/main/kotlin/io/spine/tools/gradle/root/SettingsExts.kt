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

import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.getByType

/**
 * Tells if the project settings already have
 * the [spineSettings][RootSettingsExtension] extension applied.
 *
 * @see rootExtension
 */
public val Settings.hasRootExtension: Boolean
    get() = extensions.findByType<RootSettingsExtension>() != null

/**
 * Obtains the instance of [spineSettings][RootSettingsExtension] extension
 * applied to the project settings.
 *
 * @throws org.gradle.api.UnknownDomainObjectException if the extension is not found.
 * @see hasRootExtension
 */
public val Settings.rootExtension: RootSettingsExtension
    get() = extensions.getByType<RootSettingsExtension>()
