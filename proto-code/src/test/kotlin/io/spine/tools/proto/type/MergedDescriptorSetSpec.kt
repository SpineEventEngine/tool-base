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

package io.spine.tools.proto.type

import com.google.protobuf.DescriptorProtos.FileDescriptorSet
import com.google.protobuf.Empty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`MergedDescriptorSet` should")
internal class MergedDescriptorSetSpec {

    private val descriptorSet: FileDescriptorSet = FileDescriptorSet.newBuilder()
        .addFile(Empty.getDescriptor().file.toProto())
        .build()

    @Test
    fun `expose the file set built from the descriptors`() {
        val merged = MergedDescriptorSet(descriptorSet)

        merged.fileSet().isEmpty shouldBe false
    }

    @Test
    fun `extend the known types`() {
        val merged = MergedDescriptorSet(descriptorSet)

        // Should not throw: `Empty` is a well-known type already present in the registry.
        merged.loadIntoKnownTypes()

        merged.descriptors() shouldContain Empty.getDescriptor().file.toProto()
    }
}
