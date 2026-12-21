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

package io.spine.tools.gradle.project;

import io.spine.tools.gradle.GeneratedSourceRoot;

/**
 * A set of source sets of a project.
 *
 * <p>Typically represented by the project {@link org.gradle.api.tasks.SourceSetContainer}.
 */
public interface SourceSuperset {

    /**
     * Marks the given directory as a generated code root dir.
     *
     * @param directory
     *         the directory to mark
     */
    void register(GeneratedSourceRoot directory);
}
