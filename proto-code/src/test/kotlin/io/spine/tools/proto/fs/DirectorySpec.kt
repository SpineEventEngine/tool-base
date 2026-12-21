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

package io.spine.tools.proto.fs

import io.kotest.matchers.shouldBe
import io.spine.tools.java.fs.DefaultJavaPaths
import java.nio.file.Path
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("Proto `Directory` should")
internal class DirectorySpec {

    @Test
    fun `expose the root directory name`() {
        Directory.rootName() shouldBe "proto"
    }

    @Test
    fun `create a 'proto' root under a parent directory`(@TempDir projectDir: Path) {
        val parent = DefaultJavaPaths.at(projectDir)

        val directory = Directory.rootIn(parent)

        directory.path().fileName.toString() shouldBe "proto"
        directory.path().parent shouldBe parent.path()
    }
}
