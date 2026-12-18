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

package io.spine.tools.gradle.given;

import io.spine.testing.TempDir;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;

import java.io.File;

import static org.gradle.internal.impldep.com.google.common.base.Preconditions.checkNotNull;

/**
 * A helper for configuring a Gradle project for the needs of test suites.
 *
 * <p>NOTE: the real dependencies and their resolution in tests will often lead to relatively long
 * execution times, the {@link io.spine.testing.SlowTest} annotation should be used for such
 * test cases.
 */
public final class StubProject {

    private final Project project;

    private StubProject(Project project) {
        this.project = checkNotNull(project);
    }

    /**
     * Creates a new Gradle project for the purposes of the passed test suite class.
     */
    public static StubProject createFor(Class<?> testSuiteClass) {
        var tempDir = TempDir.forClass(testSuiteClass);
        var project = createAt(tempDir);
        return new StubProject(project);
    }

    /**
     * Creates a project in the given directory.
     *
     * <p>The created project has:
     * <ul>
     *     <li>{@code java} plugin applied;
     *     <li>{@code generateProto} task;
     *     <li>{@code generateTestProto} task.
     * </ul>
     *
     * @param projectDir the {@linkplain Project#getProjectDir() root directory} of the project
     */
    public static Project createAt(File projectDir) {
        var project = ProjectBuilder.builder()
                .withProjectDir(projectDir)
                .build();
        project.getPluginManager()
               .apply("java");
        project.getTasks().register("generateProto");
        project.getTasks().register("generateTestProto");
        return project;
    }

    /**
     * Returns the underlying Gradle project.
     */
    public Project get() {
        return project;
    }
}
