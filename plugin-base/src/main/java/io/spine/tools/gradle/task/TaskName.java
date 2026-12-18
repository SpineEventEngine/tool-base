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

import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * A name of a Gradle task.
 */
public interface TaskName {

    /**
     * The prefix for a compilation task name.
     */
    String COMPILE_PREFIX = "compile";

    /**
     * The value of the name.
     *
     * <p>If an enum implements this interface, it is expected to name its constants so that
     * the {@link Enum#name()} obtains the name of the task.
     */
    String name();

    /**
     * Obtains a string value of this task name.
     */
    default String value() {
        return name();
    }

    /**
     * Obtains this task name as a path.
     *
     * <p>It is expected that the referred task belongs to the root project (a.k.a {@code :}).
     *
     * @return the name with a colon symbol ({@code :}) at the beginning
     */
    default String path() {
        return ':' + name();
    }

    /**
     * Creates a task name with the given value.
     *
     * @throws IllegalArgumentException
     *          if the given value is empty or blank
     */
    static TaskName of(String value) {
        checkNotEmptyOrBlank(value);
        return new DynamicTaskName(value);
    }
}
