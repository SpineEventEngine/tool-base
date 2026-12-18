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

import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * A root source code directory in a project or a module.
 */
@Immutable
public abstract class SourceRoot extends AbstractDirectory {

    protected SourceRoot(AbstractDirectory parent, String name) {
        super(parent.path().resolve(name));
    }

    /**
     * Obtains a subdirectory for the given source set name (such as {@code main} or {@code test})
     * for the specified programming language.
     *
     * <p>The source set is named by a plain string rather than by
     * {@code io.spine.tools.code.SourceSetName} on purpose: it keeps this package free of
     * a dependency on {@code io.spine.tools.code}, which in turn depends back on this one.
     * The blank-name check that {@code SourceSetName} performed is kept here, so that
     * a blank name cannot silently resolve to this root itself.
     *
     * @throws IllegalArgumentException
     *         if the {@code sourceSetName} is empty or blank
     */
    protected final SourceDir subDir(String sourceSetName, String language) {
        checkNotEmptyOrBlank(sourceSetName);
        var sourceSetDir = subDir(sourceSetName);
        return sourceSetDir.subDir(language);
    }

    private SourceDir subDir(String name) {
        return new SourceDir(this, name);
    }
}
