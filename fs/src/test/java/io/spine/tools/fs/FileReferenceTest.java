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

package io.spine.tools.fs;

import com.google.common.testing.NullPointerTester;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.testing.Assertions.assertIllegalArgument;
import static io.spine.testing.DisplayNames.NOT_ACCEPT_NULLS;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`FileReference` should")
class FileReferenceTest {

    @Test
    @DisplayName(NOT_ACCEPT_NULLS)
    void passNullToleranceCheck() {
        new NullPointerTester().testAllPublicStaticMethods(FileReference.class);
    }

    @Test
    @DisplayName("not be an empty string")
    void notAcceptEmptyString() {
        assertIllegalArgument(() -> FileReference.of(""));
    }

    @Test
    @DisplayName("obtain file name skipping the path")
    void obtainFileName() {
        var fileReference = FileReference.of("./../../foo/nested.js");
        var fileName = fileReference.fileName();
        assertThat(fileName).isEqualTo("nested.js");
    }

    @Test
    @DisplayName("obtain the directory skipping relative path")
    void directorySkipRelative() {
        var fileReference = FileReference.of("./../../foo/bar/f.js");
        assertEquals("foo/bar", fileReference.directory()
                                             .value());
    }

    @Test
    @DisplayName("obtain the empty directory path")
    void emptyDirectory() {
        var file = FileReference.of("./neighbour.txt");
        var directory = file.directory();
        assertThat(directory.elements())
                .containsExactly("");
    }

    @Test
    @DisplayName("create an instance using `Path` instance")
    void fromPath() {
        var path = Paths.get("./../../fiz/baz/foo.dart");
        assertThat(FileReference.of(path).value())
                .endsWith("foo.dart");
    }

    @Test
    @DisplayName("compare")
    void comparison() {
        var first = FileReference.of(Paths.get("./f1"));
        var second = FileReference.of(Paths.get("./f2"));
        assertThat(first).isLessThan(second);
        assertThat(second).isGreaterThan(first);
        assertThat(first)
                .isEqualTo(FileReference.of(Paths.get("./f1")));
    }
}
