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

package io.spine.tools.java.javadoc;

import com.google.common.testing.NullPointerTester;
import io.spine.tools.java.javadoc.JavadocEscaper.EscapeSequence;
import io.spine.testing.UtilityClassTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.spine.tools.java.javadoc.JavadocEscaper.escape;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`JavadocEscaper` utility class should")
class JavadocEscaperTest extends UtilityClassTest<JavadocEscaper> {

    JavadocEscaperTest() {
        super(JavadocEscaper.class);
    }

    @Test
    @DisplayName("escape comment beginning and ending")
    void escape_comment_beginning_and_ending() {
        assertEquals(EscapeSequence.COMMENT_ENDING.getEscaped(),
                     escape(EscapeSequence.COMMENT_ENDING.getUnescaped()));
        assertEquals(' ' + EscapeSequence.COMMENT_BEGINNING.getEscaped(),
                     escape(' ' + EscapeSequence.COMMENT_BEGINNING.getUnescaped()));
    }

    @Test
    @DisplayName("escape slash in beginning")
    void escape_slash_in_beginning() {
        var remainingJavadoc = "ABC";
        assertEquals("&#47;" + remainingJavadoc, escape('/' + remainingJavadoc));
    }

    @Test
    @DisplayName("escape HTML")
    void escape_html() {
        assertEquals(EscapeSequence.LESS_THAN.getEscaped(),
                     escape(EscapeSequence.LESS_THAN.getUnescaped()));
        assertEquals(EscapeSequence.GREATER_THAN.getEscaped(),
                     escape(EscapeSequence.GREATER_THAN.getUnescaped()));
        assertEquals(EscapeSequence.AMPERSAND.getEscaped(),
                     escape(EscapeSequence.AMPERSAND.getUnescaped()));
    }

    @Test
    @DisplayName("escape @ and back slash")
    void escape_at_and_back_slash() {
        assertEquals(EscapeSequence.AT_MARK.getEscaped(),
                     escape(EscapeSequence.AT_MARK.getUnescaped()));
        assertEquals(EscapeSequence.BACK_SLASH.getEscaped(),
                     escape(EscapeSequence.BACK_SLASH.getUnescaped()));
    }

    @Override
    protected void configure(NullPointerTester tester) {
        super.configure(tester);
        tester.testAllPublicStaticMethods(EscapeSequence.class);
    }
}
