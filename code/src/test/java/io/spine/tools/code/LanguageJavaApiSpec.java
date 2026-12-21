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

package io.spine.tools.code;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static com.google.common.truth.Truth.assertWithMessage;

/**
 * This test suite verifies that the Java API for [Language] works as expected.
 *
 * <p>For the rest of the tests, please see {@link LanguageKotlinApiSpec}.
 */
@DisplayName("`Language` Java API should expose")
class LanguageJavaApiSpec {

    @Test
    void anyLanguage() {
        var anyLanguage = AnyLanguage.willDo();
        assertMatches(anyLanguage, "anything_will.do");
        assertMatches(anyLanguage, "foo.bar");
    }

    @Test
    void kotlin() {
        assertMatches(Kotlin.lang(), "my.kt");
    }

    @Test
    void java() {
        assertMatches(Java.lang(), "pure.java");
    }

    @Test
    void javaScript() {
        assertMatches(JavaScript.lang(), "wild.js");
    }

    private static void assertMatches(Language language, String file) {
        var path = Paths.get(file);
        assertWithMessage("The language `%s` should recognize the file `%s`.", language, file)
                .that(language.matches(path))
                .isTrue();
    }
}
