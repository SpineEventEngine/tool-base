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
import io.spine.code.fs.AbstractSourceFile;

import java.nio.file.Path;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A directory with source code files.
 */
@Immutable
public abstract class SourceCodeDirectory extends AbstractDirectory {

    protected SourceCodeDirectory(Path path) {
        super(path);
    }

    public Path resolve(SourceCodeDirectory dir) {
        checkNotNull(dir);
        var result = path().resolve(dir.path());
        return result;
    }

    public Path resolve(AbstractSourceFile file) {
        checkNotNull(file);
        var result = path().resolve(file.path());
        return result;
    }
}
