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
import io.spine.value.StringTypeValue;

import java.io.Serial;

/**
 * A text of a Javadoc.
 */
@Internal
public class JavadocText extends StringTypeValue {

    private static final String OPENING_PRE = "<pre>";
    private static final String CLOSING_PRE = "</pre>";
    private static final String P_TAG = "<p>";

    @Serial
    private static final long serialVersionUID = 0L;

    private static final String LINE_SEPARATOR = System.lineSeparator();

    private JavadocText(String escapedText) {
        super(escapedText);
    }

    public static JavadocText fromEscaped(String escapedText) {
        return new JavadocText(escapedText);
    }

    public static JavadocText fromUnescaped(String unescapedText) {
        return new JavadocText(JavadocEscaper.escape(unescapedText));
    }

    /**
     * Wraps the text in {@code <pre>} tags.
     *
     * @return the text wrapped in the tags
     */
    public JavadocText inPreTags() {
        var inTags = OPENING_PRE +
                LINE_SEPARATOR +
                JavadocEscaper.escape(value()) +
                CLOSING_PRE +
                LINE_SEPARATOR;
        return new JavadocText(inTags);
    }

    public JavadocText withNewLine() {
        return new JavadocText(value() + LINE_SEPARATOR);
    }

    public JavadocText withPTag() {
        return new JavadocText(P_TAG + value());
    }

    public static String lineSeparator() {
        return LINE_SEPARATOR;
    }
}
