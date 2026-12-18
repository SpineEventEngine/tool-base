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

import org.gradle.api.provider.Property

/**
 * Provides a way to set versions of Spine SDK components and other libraries
 * to be loaded as the dependencies of the project settings to
 * which [SettingsPlugin] is applied.
 */
public abstract class Versions {

    public abstract val base: Property<String>
    public abstract val change: Property<String>
    public abstract val baseTypes: Property<String>
    public abstract val compiler: Property<String>
    public abstract val coreJvm: Property<String>
    public abstract val gcloud: Property<String>
    public abstract val money: Property<String>
    public abstract val rdbms: Property<String>
    public abstract val time: Property<String>
    public abstract val toolBase: Property<String>
    public abstract val validation: Property<String>
    public abstract val web: Property<String>

    @JvmField
    public val map: MutableMap<String, String> = mutableMapOf()
}
