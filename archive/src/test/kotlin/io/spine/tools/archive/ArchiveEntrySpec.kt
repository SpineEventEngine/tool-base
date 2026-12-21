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

package io.spine.tools.archive

import io.kotest.assertions.throwables.shouldThrow
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ArchiveEntry` should")
internal class ArchiveEntrySpec {

    @Test
    fun `fail to parse bytes which are not a descriptor set`() {
        val entry = ArchiveEntry.of(byteArrayOf(1, 2, 3, 4))

        shouldThrow<IllegalStateException> {
            entry.asDescriptorSet()
        }
    }
}
