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

package io.spine.tools.proto.type;

import io.spine.annotation.VisibleForTesting;
import com.google.common.collect.ImmutableSet;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorSet;
import io.spine.annotation.Internal;
import io.spine.code.proto.FileSet;

/**
 * A view on a {@code FileDescriptorSet} after merging.
 */
@Internal
public final class MergedDescriptorSet {

    private final ImmutableSet<FileDescriptorProto> descriptors;
    private final FileSet fileSet;

    MergedDescriptorSet(FileDescriptorSet descriptorSet) {
        this.descriptors = ImmutableSet.copyOf(descriptorSet.getFileList());
        this.fileSet = FileSet.of(descriptors);
    }

    /**
     * Extends the {@code KnownTypes} of this application with the descriptor set.
     */
    public void loadIntoKnownTypes() {
        MoreKnownTypes.extendWith(fileSet);
    }

    /**
     * Obtains the file set from the descriptor set.
     */
    public FileSet fileSet() {
        return fileSet;
    }

    @VisibleForTesting
    ImmutableSet<FileDescriptorProto> descriptors() {
        return descriptors;
    }
}
