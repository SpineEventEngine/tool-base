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

import com.google.common.truth.BooleanSubject;
import com.google.common.truth.FailureMetadata;
import com.google.common.truth.Subject;
import io.spine.tools.gradle.task.TaskDependencies;
import io.spine.tools.gradle.task.TaskName;
import org.jspecify.annotations.Nullable;
import org.gradle.api.Task;

import static com.google.common.truth.Truth.assertThat;

public final class TaskSubject extends Subject {

    private final @Nullable Task actual;

    private TaskSubject(FailureMetadata metadata, @Nullable Task actual) {
        super(metadata, actual);
        this.actual = actual;
    }

    /**
     * Obtains factory for creating task subjects for actual values.
     */
    public static Factory<TaskSubject, Task> tasks() {
        return TaskSubject::new;
    }

    /**
     * Creates a subject of verifying if the actual value of this subject depends on
     * the passed task.
     */
    public BooleanSubject dependsOn(Task task) {
        return assertThat(TaskDependencies.dependsOn(actual, task));
    }

    /**
     * Creates a subject of verifying if the actual value of this subject depends on
     * the task with the passed name.
     */
    public BooleanSubject dependsOn(TaskName taskName) {
        return assertThat(TaskDependencies.dependsOn(actual, taskName));
    }

    /**
     * Creates a subject to verify that the passed task depends on the actual value of this subject.
     */
    public BooleanSubject isDependencyOf(Task task) {
        return assertThat(TaskDependencies.dependsOn(task, actual));
    }
}
