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

package io.spine.tools.gradle;

import io.spine.annotation.VisibleForTesting;
import io.spine.tools.fs.AbstractDirectory;
import org.gradle.api.Project;

import java.nio.file.Path;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A root directory to generate source code into.
 */
public final class GeneratedSourceRoot extends AbstractDirectory {

    @VisibleForTesting
    @SuppressWarnings("DuplicateStringLiteralInspection") // Used in another context.
    static final String GENERATED = "generated";

    private GeneratedSourceRoot(Path path) {
        super(path);
    }

    /**
     * Obtains the generated source code root directory of the given project.
     */
    public static GeneratedSourceRoot of(Project project) {
        checkNotNull(project);
        var projectDir = project.getProjectDir().toPath();
        var generatedDir = projectDir.resolve(GENERATED);
        return new GeneratedSourceRoot(generatedDir);
    }

    /**
     * Obtains the generated code directory which belongs to the source set with the given name.
     */
    public GeneratedSourceSet sourceSet(String name) {
        checkNotNull(name);
        var path = path().resolve(name);
        return new GeneratedSourceSet(path);
    }

}
