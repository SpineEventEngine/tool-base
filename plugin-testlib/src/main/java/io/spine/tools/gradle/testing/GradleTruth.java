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

package io.spine.tools.gradle.testing;

import org.jspecify.annotations.Nullable;
import org.gradle.api.Task;

import static com.google.common.truth.Truth.assertAbout;
import static io.spine.tools.gradle.testing.TaskSubject.tasks;

/**
 * Assertions for Gradle Subjects.
 */
public class GradleTruth {

    /**
     * Prevents instantiation of this utility class.
     */
    private GradleTruth() {
    }

    /**
     * Creates a subject for the passed task.
     */
    public static TaskSubject assertThat(@Nullable Task task) {
        return assertAbout(tasks()).that(task);
    }
}
