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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.testing.Assertions.assertIllegalArgument;

@DisplayName("`DirectoryReference` should")
class DirectoryReferenceTest {

    @Test
    @DisplayName("not be empty")
    void notEmpty() {
        assertIllegalArgument(() -> DirectoryReference.of(""));
    }

    @Test
    @DisplayName("provide names it consists from")
    void provideDirectoryNames() {
        var reference = DirectoryReference.of("a/b/c");
        assertThat(reference.elements()).containsAtLeast("a", "b", "c");
    }

    @Test
    @DisplayName("compare instances alphabetically")
    void comparison() {
        var ref1 = "a/b1";
        var r1 = DirectoryReference.of(ref1);
        var r2 = DirectoryReference.of("a/b2");

        assertThat(r1.compareTo(r2))
                .isLessThan(0);
        assertThat(r2.compareTo(r1))
                .isGreaterThan(0);
        assertThat(r1.compareTo(DirectoryReference.of(ref1)))
                .isEqualTo(0);
    }
}
