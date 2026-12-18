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
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.tools.gradle.project.Projects.sourceSet;
import static org.gradle.api.tasks.SourceSet.MAIN_SOURCE_SET_NAME;
import static org.gradle.api.tasks.SourceSet.TEST_SOURCE_SET_NAME;

@DisplayName("`ProjectSourceSuperset` should")
class ProjectSourceSupersetTest {

    private Project project;

    @BeforeEach
    void setUp(@TempDir Path projectPath) {
        project = ProjectBuilder.builder()
                .withProjectDir(projectPath.toFile())
                .build();
        project.getPluginManager()
               .apply(JavaPlugin.class);
    }

    @Test
    @DisplayName("mark a given generated code root as a source set in `main` scope")
    void addSourceSet() {
        checkMarks(MAIN_SOURCE_SET_NAME);
    }

    @Test
    @DisplayName("mark a given generated code root as a source set in `test` scope")
    void addTestSourceSet() {
        checkMarks(TEST_SOURCE_SET_NAME);
    }

    private void checkMarks(String sourceSetName) {
        var root = GeneratedSourceRoot.of(project);
        var structure = ProjectSourceSuperset.of(project);
        structure.register(root);

        var sourceSet = sourceSet(project, sourceSetName);
        var javaDirs = sourceSet.getJava();
        var generatedSourceSet = root.sourceSet(sourceSetName);
        assertThat(javaDirs.getSrcDirs()).containsAtLeast(generatedSourceSet.java().toFile(),
                                                          generatedSourceSet.grpc().toFile(),
                                                          generatedSourceSet.spine().toFile());
        assertThat(sourceSet.getResources().getSrcDirs())
                .contains(generatedSourceSet.resources().toFile());
    }
}
