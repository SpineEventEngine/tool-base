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

package io.spine.tools.archive;

import com.google.protobuf.DescriptorProtos.FileDescriptorSet;
import io.spine.annotation.Internal;
import io.spine.code.proto.FileDescriptorSetReader;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.code.proto.FileDescriptorSetReader.tryParse;

/**
 * A snapshot of an archive entry.
 */
@Internal
public final class ArchiveEntry {

    private final byte[] bytes;

    private ArchiveEntry(byte[] bytes) {
        this.bytes = bytes;
    }

    /**
     * Creates a new instance.
     *
     * <p>Note that the passed {@code bytes} are not copied. Do not edit the array after calling
     * this method.
     */
    static ArchiveEntry of(byte[] bytes) {
        checkNotNull(bytes);
        return new ArchiveEntry(bytes);
    }

    /**
     * Attempts to {@linkplain FileDescriptorSetReader#tryParse(byte[]) parse} this entry as
     * a {@code FileDescriptorSet}.
     *
     * @return the parsed set
     * @throws java.lang.IllegalStateException if parsing fails
     */
    public FileDescriptorSet asDescriptorSet() {
        var result = tryParse(bytes).orElseThrow(
                () -> new IllegalStateException("Failed to parse a descriptor set.")
        );
        return result;
    }
}
