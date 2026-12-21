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

package io.spine.tools.gradle;

import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Supplier;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.tools.gradle.GeneratedSourceRoot.GENERATED;
import static io.spine.tools.gradle.GeneratedSourceSet.GRPC;
import static io.spine.tools.gradle.GeneratedSourceSet.JAVA;
import static io.spine.tools.gradle.GeneratedSourceSet.RESOURCES;
import static io.spine.tools.gradle.GeneratedSourceSet.SPINE;

@DisplayName("`GeneratedSourceRoot` should")
class GeneratedSourceRootTest {

    private Path projectDir;
    private GeneratedSourceRoot sourceRoot;

    @BeforeEach
    void setUp(@TempDir Path dir) throws IOException {
        var realPath = dir.toRealPath();
        var project = ProjectBuilder.builder()
                .withProjectDir(realPath.toFile())
                .build();
        projectDir = realPath;
        sourceRoot = GeneratedSourceRoot.of(project);
    }

    @Test
    @DisplayName("resolve '$projectDir/generated'")
    void resolveToGenerated() {
        var generated = projectDir.resolve(GENERATED);
        var absoluteActual = sourceRoot.path();
        assertThat((Object) absoluteActual).isEqualTo(generated);
    }

    @Test
    @DisplayName("obtain a source set subdirectory")
    void obtainSourceSet() {
        var sourceSetName = "dysfunctional-test";
        var sourceSet = sourceRoot.sourceSet(sourceSetName);
        assertThat(sourceSet).isNotNull();
        var subdirectory = sourceSet.path();
        var expectedSubdirectory = projectDir.resolve(GENERATED)
                                             .resolve(sourceSetName);
        assertThat((Object) subdirectory).isEqualTo(expectedSubdirectory);
    }

    @Nested
    @DisplayName("obtain a source set which should")
    class GeneratedSourceSetTest {

        private GeneratedSourceSet sourceSet;

        @BeforeEach
        void setUp() {
            sourceSet = sourceRoot.sourceSet("disintegration-test");
        }

        @Test
        @DisplayName("obtain `java` subdir")
        void java() {
            testSubDir(JAVA, sourceSet::java);
        }

        @Test
        @DisplayName("obtain `spine` subdir")
        void spine() {
            testSubDir(SPINE, sourceSet::spine);
        }

        @Test
        @DisplayName("obtain `grpc` subdir")
        void grpc()  {
            testSubDir(GRPC, sourceSet::grpc);
        }

        @Test
        @DisplayName("obtain `resources` subdir")
        void resources() {
            testSubDir(RESOURCES, sourceSet::resources);
        }

        private void testSubDir(String name, Supplier<Path> selector) {
            var javaSubdir = selector.get();
            assertThat((Object) javaSubdir).isEqualTo(sourceSet.path()
                                                               .resolve(name));
        }
    }
}
