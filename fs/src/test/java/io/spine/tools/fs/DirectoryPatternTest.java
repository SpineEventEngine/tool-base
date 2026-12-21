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

import com.google.common.testing.EqualsTester;
import com.google.common.testing.NullPointerTester;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.testing.Assertions.assertIllegalArgument;
import static io.spine.testing.Assertions.assertIllegalState;
import static io.spine.testing.DisplayNames.NOT_ACCEPT_NULLS;
import static io.spine.tools.fs.DirectoryPattern.INCLUDE_NESTED;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("`DirectoryPattern` should")
class DirectoryPatternTest {

    @Test
    @DisplayName(NOT_ACCEPT_NULLS)
    void passNullToleranceCheck() {
        new NullPointerTester().testAllPublicStaticMethods(DirectoryPattern.class);
    }

    @Test
    @DisplayName("not be empty")
    void notEmpty() {
        assertIllegalArgument(() -> DirectoryPattern.of(""));
    }

    @Test
    @DisplayName("be equal if directory name and inclusion are same")
    void equals() {
        new EqualsTester()
                .addEqualityGroup(DirectoryPattern.of("a"), DirectoryPattern.of("a"))
                .addEqualityGroup(DirectoryPattern.of("b"))
                .addEqualityGroup(DirectoryPattern.of("b/*"))
                .testEquals();
    }

    @Nested
    @DisplayName("obtain a directory name for")
    class DirName {

        @Test
        @DisplayName("non-nested format")
        void nameForNonNested() {
            var name = "original";
            var pattern = DirectoryPattern.of(name);
            assertDirName(pattern, name);
        }

        @Test
        @DisplayName("nested format")
        void nameForNested() {
            var pattern = DirectoryPattern.of("work/*");
            assertDirName(pattern, "work");
        }

        private void assertDirName(DirectoryPattern pattern, String expectedName) {
            assertThat(pattern.directoryName().value()).isEqualTo(expectedName);
        }
    }

    @Nested
    @DisplayName("match")
    class Matching {

        private void assertTransform(DirectoryPattern pattern,
                                     String originReference,
                                     String expectedReference) {
            var origin = DirectoryReference.of(originReference);
            var transformed = pattern.transform(origin);
            assertThat(transformed.value())
                    .isEqualTo(expectedReference);
        }

        @Test
        @DisplayName("match the same directory")
        void matchSame() {
            var name = "protos";
            var pattern = DirectoryPattern.of(name);
            var matches = matches(pattern, name);
            assertTrue(matches);
            assertTransform(pattern, name, name);
        }


        @Test
        @DisplayName("nested directories if specified")
        void matchNested() {
            var pattern = DirectoryPattern.of("foo/*");
            var directory = "foo/bar";
            var matches = matches(pattern, directory);
            assertTrue(matches);
            assertTransform(pattern, directory, directory);
        }

        @Nested
        @DisplayName("a directory if it matches")
        class DirIfMatches {

            @Test
            @DisplayName("a pattern ending")
            void matchAccordingToPatternEnding() {
                var pattern = DirectoryPattern.of("base/nested");
                var directory = "nested";
                var matches = matches(pattern, directory);
                assertTrue(matches);
                assertTransform(pattern, directory, pattern.directoryName().value());
            }

            @Test
            @DisplayName("a middle element of the pattern")
            void matchAccordingToPatternMiddle() {
                var pattern = DirectoryPattern.of("base/nested" + INCLUDE_NESTED);
                var directory = "nested/l2";
                var matches = matches(pattern, directory);
                assertTrue(matches);
                assertTransform(pattern, directory, "base/nested/l2");
            }
        }
    }

    @Test
    @DisplayName("not match nested directories by default")
    void notMatchNested() {
        var pattern = DirectoryPattern.of("first");
        var matches = matches(pattern, "first/second");
        assertFalse(matches);
    }


    @Test
    @DisplayName("not match a directory only if the root is same")
    void notMatchIfOnlyRootSame() {
        var pattern = DirectoryPattern.of("proto/spine/base" + INCLUDE_NESTED);
        var directory = "spine/users";
        var matches = matches(pattern, directory);
        assertFalse(matches);
    }

    @Test
    @DisplayName("not match if pattern is longer than directory reference")
    void notMatchIfPatternIsLonger() {
        var pattern = DirectoryPattern.of("spine/foo/bar" + INCLUDE_NESTED);
        var matches = matches(pattern, "spine/foo");
        assertFalse(matches);
    }

    @Test
    @DisplayName("not transform if not matches")
    void notTransformNonMatching() {
        var pattern = DirectoryPattern.of("a");
        var directory = DirectoryReference.of("b");
        assertIllegalState(() -> pattern.transform(directory));
    }

    private static boolean matches(DirectoryPattern pattern, String directoryToMatch) {
        var directory = DirectoryReference.of(directoryToMatch);
        return pattern.matches(directory);
    }

    @Test
    @DisplayName("cut the trailing separator in the directory name")
    void cutSuffix() {
        var pureRef = "r/e";
        var dir = DirectoryPattern.of(pureRef + '/').directoryName();
        assertThat(dir.value())
                .isEqualTo(pureRef);

        dir = DirectoryPattern.of(pureRef + INCLUDE_NESTED).directoryName();
        assertThat(dir.value())
                .isEqualTo(pureRef);
    }

    @Nested
    @DisplayName("compare instances")
    class Comparison {

        private DirectoryPattern p1;
        private DirectoryPattern p2;

        @Test
        @DisplayName("alphabetically")
        void asText() {
            var pat1 = "a/b/";
            p1 = DirectoryPattern.of(pat1);
            p2 = DirectoryPattern.of("c/d/");

            assertCompareSymmetrically();
            assertThat(p1.compareTo(DirectoryPattern.of(pat1)))
                    .isEqualTo(0);
        }

        @Test
        @DisplayName("taking in account suffix")
        void withSuffix() {
            p1 = DirectoryPattern.of("a/b/");
            p2 = DirectoryPattern.of("a/b" + INCLUDE_NESTED);

            assertCompareSymmetrically();
        }

        private void assertCompareSymmetrically() {
            assertThat(p1.compareTo(p2)).isLessThan(0);
            assertThat(p2.compareTo(p1)).isGreaterThan(0);
        }
    }

    @Test
    @DisplayName("prohibit infix wildcard")
    void noInfix() {
        assertIllegalArgument(() -> DirectoryPattern.of("something/in/*/between"));
    }
}
