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

package io.spine.tools.gradle.task;

import io.spine.annotation.VisibleForTesting;

/**
 * Names of Gradle tasks defined by the {@code base} plugin.
 *
 * @see <a href="https://docs.gradle.org/current/userguide/base_plugin.html#sec:base_tasks">
 *         the plugin doc</a>
 */
public enum BaseTaskName implements TaskName {

    /**
     * Deletes the temporary build artifacts.
     */
    clean,

    /**
     * The aggregate task that assembles all the artifacts of this project.
     */
    assemble,

    /**
     * A lifecycle task that marks the project verification routines,
     * such as static code analysis, executing tests, etc.
     */
    check,

    /**
     * A lifecycle task that builds everything in the project, including running tests,
     * producing production artifacts, and generating documentation.
     */
    build,

    /**
     * The task that prints basic Gradle usage instructions.
     *
     * <p>This task is primarily used in tests on bare-bones Gradle projects where other
     * tasks are not available.
     */
    @VisibleForTesting
    help
}
