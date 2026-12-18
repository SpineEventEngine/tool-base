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

import io.spine.tools.gradle.GeneratedSourceRoot;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;

import static com.google.common.truth.Truth.assertThat;

@DisplayName("`MemoizingSourceSuperset` should")
class MemoizingSourceSupersetTest {

    private Project project;

    @BeforeEach
    void setUp(@TempDir File projectDir) {
        project = ProjectBuilder.builder()
                .withProjectDir(projectDir)
                .build();
    }

    @Test
    @DisplayName("memoize given directory")
    void memoizeDirs() {
        var structure = new MemoizingSourceSuperset();
        var sourceRoot = GeneratedSourceRoot.of(project);
        structure.register(sourceRoot);

        assertThat(structure.javaSourceDirs()).contains(sourceRoot.path());
    }
}
