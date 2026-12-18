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

package io.spine.tools.fs;

import com.google.errorprone.annotations.Immutable;

import java.nio.file.Path;

import static io.spine.tools.fs.DirectoryName.descriptors;
import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * A directory with descriptor files.
 */
@Immutable
public final class DescriptorsDir extends AbstractDirectory {

    private DescriptorsDir(BuildRoot parent, String name) {
        super(parent.path().resolve(name));
    }

    DescriptorsDir(BuildRoot parent) {
        this(parent, descriptors.value());
    }

    /**
     * Obtains the path to a sub-directory containing descriptor set files
     * for the source set of interest.
     *
     * @param sourceSet
     *          the name of the source set, such as {@code "main"} or {@code "test"}
     */
    public Path forSourceSet(String sourceSet) {
        checkNotEmptyOrBlank(sourceSet);
        return path().resolve(sourceSet);
    }
}
