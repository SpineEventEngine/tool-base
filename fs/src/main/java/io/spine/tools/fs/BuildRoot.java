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

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.tools.fs.DirectoryName.build;

/**
 * The root directory for build output.
 */
@Immutable
public final class BuildRoot extends AbstractDirectory {

    private BuildRoot(DefaultPaths module) {
        super(module.path()
                    .resolve(build.value()));
    }

    /**
     * Creates an instance under the specified project root directory.
     */
    static BuildRoot of(DefaultPaths project) {
        checkNotNull(project);
        return new BuildRoot(project);
    }

    /**
     * Obtains the instance referencing the {@code build/descriptors} directory.
     */
    public DescriptorsDir descriptors() {
        return new DescriptorsDir(this);
    }
}
