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

package io.spine.tools.proto.fs;

import io.spine.annotation.Internal;
import io.spine.tools.fs.AbstractDirectory;
import io.spine.tools.fs.SourceCodeDirectory;

import java.nio.file.Path;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A proto source code directory.
 */
@Internal
public final class Directory extends SourceCodeDirectory {

    private static final String ROOT_NAME = "proto";

    private Directory(Path path) {
        super(path);
    }

    /**
     * Creates a new instance.
     */
    static Directory at(Path path) {
        checkNotNull(path);
        return new Directory(path);
    }

    /**
     * Obtains a short name for the root directory containing Protobuf code.
     */
    public static String rootName() {
        return ROOT_NAME;
    }

    /**
     * Creates an instance of the root directory named {@code "proto"}.
     */
    public static Directory rootIn(AbstractDirectory parent) {
        checkNotNull(parent);
        var path = parent.path().resolve(ROOT_NAME);
        return at(path);
    }
}
