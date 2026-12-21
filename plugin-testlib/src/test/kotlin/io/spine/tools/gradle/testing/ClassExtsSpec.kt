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

package io.spine.tools.gradle.testing

import io.kotest.matchers.shouldBe
import org.gradle.api.Plugin
import org.gradle.api.plugins.JavaPlugin
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Class` extensions should")
internal class ClassExtsSpec {

    @Suppress("UNCHECKED_CAST")
    private val pluginClass: Class<Plugin<*>> =
        JavaPlugin::class.java as Class<Plugin<*>>

    @Test
    fun `obtain the resource directory containing a plugin descriptor`() {
        val dir = pluginClass.resourceDir("io.spine.testlib.stub")

        dir.isDirectory shouldBe true
        // The returned directory is the one which contains `META-INF`.
        dir.resolve("META-INF/gradle-plugins/io.spine.testlib.stub.properties")
            .exists() shouldBe true
    }
}
