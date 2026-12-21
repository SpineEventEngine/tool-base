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

import io.spine.annotation.Internal;
import io.spine.code.proto.FileSet;
import io.spine.code.proto.TypeSet;
import io.spine.type.KnownTypes;

import java.io.File;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A utility for extending the system {@link KnownTypes}.
 *
 * <p>When performing build-time model processing, it may be necessary to add all the processed
 * types to the set of known types. This utility provides the only way to add new types to
 * the system.
 */
@Internal
public final class MoreKnownTypes {

    /**
     * Prevents the utility class instantiation.
     */
    private MoreKnownTypes() {
    }

    /**
     * Reads a {@code FileDescriptorSet} from the given file and adds the described types
     * to the known types.
     *
     * @param descriptorSetFile
     *         the descriptor file to read
     * @implNote This operation is potentially time-consuming.
     *           Minimize calls to this method if possible.
     */
    public static void extendWith(File descriptorSetFile) {
        checkNotNull(descriptorSetFile);
        checkArgument(descriptorSetFile.exists());

        var protoFiles = FileSet.parse(descriptorSetFile);
        extendWith(protoFiles);
    }

    /**
     * Extents {@link KnownTypes} with the types from the specified files.
     *
     * @param protoFiles
     *         the files to get the types for extension
     */
    public static void extendWith(FileSet protoFiles) {
        checkNotNull(protoFiles);
        var types = TypeSet.from(protoFiles);
        KnownTypes.Holder.extendWith(types);
    }
}
