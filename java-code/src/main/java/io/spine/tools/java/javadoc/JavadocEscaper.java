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

import io.spine.annotation.Internal;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.tools.java.javadoc.JavadocEscaper.EscapeSequence.fromBeginningOf;

/**
 * Escaper for a Javadoc text.
 *
 * <p>If a Javadoc text received from a source, that has no knowledge of
 * the Javadoc text restrictions, then such text should be escaped using {@link #escape(String)}.
 *
 * <p>Example of such source is a comment from ".proto" file. In particular,
 * a person that writes a comment in ".proto" file does not know,
 * that {@literal "<"} and {@literal ">"} should not appear in Javadoc.
 */
@Internal
public final class JavadocEscaper {

    /** Prevents instantiation of this utility class. */
    private JavadocEscaper() {
    }

    /**
     * Escapes the {@link EscapeSequence} from a Javadoc text.
     *
     * <p>If a Javadoc text starts with a slash, it will be interpreted like a comment ending.
     * To handle this case, we should add "*" before a Javadoc text.
     *
     * @param javadocText the unescaped Javadoc text
     * @return the escaped Javadoc text
     */
    public static String escape(String javadocText) {
        checkNotNull(javadocText);
        var escapedJavadocBuilder = new StringBuilder(javadocText.length() * 2);

        var unescapedPartBuilder = new StringBuilder('*' + javadocText);
        while (unescapedPartBuilder.length() != 0) {
            var escapedString = fromBeginningOf(unescapedPartBuilder.toString());

            if (escapedString != null) {
                escapedJavadocBuilder.append(escapedString.getEscaped());
                unescapedPartBuilder.delete(0, escapedString.getUnescaped()
                                                            .length());
            } else {
                escapedJavadocBuilder.append(unescapedPartBuilder.charAt(0));
                unescapedPartBuilder.deleteCharAt(0);
            }
        }

        // Remove added "*" in the beginning.
        return escapedJavadocBuilder.substring(1);
    }

    /**
     * Enumeration of the sequences, that should be escaped in a Javadoc text.
     */
    public enum EscapeSequence {
        COMMENT_BEGINNING("/*", "/&#42;"),
        COMMENT_ENDING("*/", "*&#47;"),
        BACK_SLASH("\\", "&#92;"),
        AT_MARK("@", "&#64;"),
        AMPERSAND("&", "&amp;"),
        LESS_THAN("<", "&lt;"),
        GREATER_THAN(">", "&gt;");

        /**
         * A sequence that should be escaped in a Javadoc text.
         */
        private final String unescaped;

        /**
         * The escaped string for the unescaped string.
         */
        private final String escaped;

        EscapeSequence(String unescaped, String escaped) {
            this.unescaped = unescaped;
            this.escaped = escaped;
        }

        /**
         * Returns an {@code EscapeSequence} element if the beginning of the Javadoc
         * text starts with an unescaped version of one of {@code EscapeSequence}.
         *
         * @param javadocText the Javadoc text
         * @return the {@code EscapeSequence} element
         */
        public static EscapeSequence fromBeginningOf(String javadocText) {
            checkNotNull(javadocText);

            for (var escapedCharacter : values()) {
                if (javadocText.startsWith(escapedCharacter.unescaped)) {
                    return escapedCharacter;
                }
            }

            return null;
        }

        public String getEscaped() {
            return escaped;
        }

        public String getUnescaped() {
            return unescaped;
        }
    }
}
