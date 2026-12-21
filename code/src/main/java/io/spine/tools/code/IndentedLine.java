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

/**
 * A code line as it appears in a source code file.
 *
 * <p>Consists of the code itself and the level on which the code is indented.
 *
 * <p>For example, the code inside the {@code if} block is one unit deeper than the {@code if}
 * declaration itself.
 */
@Internal
@Immutable
public final class IndentedLine extends Line {

    /** The level of indentation before the code. */
    private final Indent indent;

    /** The line of code to be executed. */
    private final Line code;

    private IndentedLine(Indent indent, Line code) {
        super(indent + code.text());
        this.code = code;
        this.indent = indent;
    }

    /**
     * Creates a new instance with the specified indentation and code.
     */
    @SuppressWarnings("UnnecessarilyQualifiedStaticUsage") // for better readability
    public static IndentedLine of(Indent indent, String code) {
        var pure = Line.of(code);
        return of(indent, pure);
    }

    /**
     * Creates a new instance with the specified indentation and code.
     */
    private static IndentedLine of(Indent indent, Line code) {
        return new IndentedLine(indent, code);
    }

    /**
     * Obtains a line with the indent level adjusted by the specified value.
     *
     * <p>The passed value of shift can be negative, but the resulting indentation
     * should be still greater or equal to zero.
     *
     * <p>If zero shift passed, this line is returned.
     *
     * @param shift
     *         the offset for levels of indentation
     *
     * @return a new line with the adjusted indent level
     */
    public IndentedLine adjustLevelBy(int shift) {
        if (shift == 0) {
            return this;
        }
        var newIndent = indent.shifted(shift);
        return new IndentedLine(newIndent, code);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof IndentedLine other)) {
            return false;
        }
        var codeEquals = code.equals(other.code);
        var indentEquals = indent.equals(other.indent);
        return codeEquals && indentEquals;
    }

    @Override
    public int hashCode() {
        return code.hashCode() * 31 + indent.hashCode();
    }
}
