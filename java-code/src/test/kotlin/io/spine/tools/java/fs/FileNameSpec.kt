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

package io.spine.tools.java.fs

import io.kotest.matchers.shouldBe
import io.spine.option.EntityOption
import java.nio.file.Paths
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Java `FileName` should")
internal class FileNameSpec {

    @Test
    fun `obtain the name for a type`() {
        FileName.forType("MyType").value() shouldBe "MyType.java"
    }

    @Test
    fun `obtain the name for an enum`() {
        val enumProto = EntityOption.Kind.getDescriptor().toProto()
        FileName.forEnum(enumProto).value() shouldBe "${enumProto.name}.java"
    }

    @Test
    fun `tell whether a path points to a Java file`() {
        FileName.isJava(Paths.get("Foo.java")) shouldBe true
        FileName.isJava(Paths.get("Foo.kt")) shouldBe false
    }
}
