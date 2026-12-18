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
import static io.spine.tools.fs.DirectoryName.generated;

/**
 * A root directory for the generated source code.
 */
@Immutable
public abstract class Generated extends SourceRoot {

    protected Generated(AbstractDirectory projectDir) {
        super(projectDir, generated.value());
    }

    /**
     * Obtains the directory with the code generated for the given source set.
     *
     * @param sourceSetName
     *         the name of the source set, such as {@code "main"} or {@code "test"}
     * @throws IllegalArgumentException
     *         if the {@code sourceSetName} is empty or blank
     */
    public abstract SourceDir dir(String sourceSetName);
}
