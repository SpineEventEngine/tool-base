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

package io.spine.tools.gradle.testing

import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`GradleTruth` should")
internal class GradleTruthSpec {

    private lateinit var project: Project
    private lateinit var taskA: Task
    private lateinit var taskB: Task

    @BeforeEach
    fun createTasks() {
        project = ProjectBuilder.builder().build()
        taskA = project.tasks.register("taskA").get()
        taskB = project.tasks.register("taskB").get()
        taskB.dependsOn(taskA)
    }

    @Test
    fun `assert a task dependency`() {
        GradleTruth.assertThat(taskB)
            .dependsOn(taskA)
            .isTrue()
    }

    @Test
    fun `assert the absence of a task dependency`() {
        GradleTruth.assertThat(taskA)
            .dependsOn(taskB)
            .isFalse()
    }

    @Test
    fun `assert that a task is a dependency of another`() {
        GradleTruth.assertThat(taskA)
            .isDependencyOf(taskB)
            .isTrue()
    }

    @Test
    fun `assert a task dependency by task name`() {
        val taskName = object : io.spine.tools.gradle.task.TaskName {
            override fun name(): String = "taskA"
        }
        GradleTruth.assertThat(taskB)
            .dependsOn(taskName)
            .isTrue()
    }
}
