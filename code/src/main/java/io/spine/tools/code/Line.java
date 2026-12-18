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

import com.google.errorprone.annotations.Immutable;
import io.spine.annotation.Internal;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A source code line.
 *
 * <p>The line is not aware of {@linkplain IndentedLine indentation}.
 */
@Internal
@Immutable
public class Line implements Element{

    private final String text;

    /**
     * Creates a new line with the passed text.
     */
    protected Line(String text) {
        this.text = checkNotNull(text);
    }

    /**
     * Obtains the text of the line.
     */
    @Override
    public final String text() {
        return text;
    }

    /**
     * Obtains a code line with the specified content.
     */
    public static Line of(String text) {
        checkNotNull(text);
        return new Line(text);
    }

    /**
     * Obtains an empty code line.
     */
    public static Line emptyLine() {
        return of("");
    }

    @Override
    public boolean equals(Object o) {
        return (this == o)
                || ((o instanceof Line other) && text.equals(other.text));
    }

    @Override
    public int hashCode() {
        return text.hashCode();
    }

    @Override
    public String toString() {
        return text;
    }
}
