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

import io.spine.annotation.VisibleForTesting;
import com.google.common.collect.ImmutableList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static java.lang.String.format;

/**
 * Creates a Gradle script which points to the root directory of the project.
 *
 * <p>The variable {@link #VAR_NAME} should be later used for referencing dependencies
 * in the test Gradle subprojects.
 */
final class TestEnvGradle {

    private static final String VAR_NAME = "enclosingRootDir";
    @VisibleForTesting
    static final String FILE_NAME = "test-env.gradle";

    private final Path rootProjectDir;
    private final Path projectDir;

    TestEnvGradle(Path projectDir) {
        this.rootProjectDir = RootProject.path();
        this.projectDir = projectDir;
    }

    void createFile() throws IOException {
        var testEnvFile = path();
        var lines = content();
        Files.write(testEnvFile, lines);
    }

    Path path() {
        return projectDir.resolve(FILE_NAME);
    }

    private List<String> content() {
        var unixLikeRootPath = rootProjectDir.toString().replace('\\', '/');
        List<String> lines = ImmutableList.of(
                "ext {",
                format("    %s = '%s'", VAR_NAME, unixLikeRootPath),
                "}"
        );
        return lines;
    }
}
