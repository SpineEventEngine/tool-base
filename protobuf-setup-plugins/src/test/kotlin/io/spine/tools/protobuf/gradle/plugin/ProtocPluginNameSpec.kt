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

package io.spine.tools.protobuf.gradle.plugin

import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.spine.tools.protobuf.gradle.ProtocPluginName
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * This test suite guards against accidental refactoring enum names coming
 * in the [io.spine.tools.protobuf.gradle.ProtocPluginName] enum in small caps to uppercase (as it's customary for enums).
 */
@DisplayName("`ProtocPluginName` should")
internal class ProtocPluginNameSpec {

    @Test
    fun `have 'kotlin' name`() {
        ProtocPluginName.kotlin.name shouldBe "kotlin"
    }

    @Test
    fun `declare all known protoc plugins in lower camel case`() {
        // Order-independent: the test only cares that all known names are present
        // (with their exact lower-camel-case spelling) and that there are no extras.
        ProtocPluginName.entries.map { it.name } shouldContainExactlyInAnyOrder listOf(
            "java", "kotlin", "js", "grpc", "spineProtoc", "dart"
        )
    }
}
