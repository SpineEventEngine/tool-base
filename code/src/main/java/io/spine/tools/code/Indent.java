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

import java.io.Serial;
import java.io.Serializable;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;

/**
 * A non-negative indentation of the generated code.
 */
@Internal
@Immutable
public final class Indent implements Element, Serializable {

    @Serial
    private static final long serialVersionUID = 0L;
    private static final String SPACE = " ";

    private static final Indent TWO = new Indent(2, 0);
    private static final Indent FOUR = new Indent(4, 0);

    /**
     * The number of {@link #SPACE} characters are put for each {@link #level} of indentation.
     */
    private final int size;

    /**
     * The level of indentation.
     *
     * <p>This field defines a number of times the code would be shifted.
     */
    private final int level;

    /**
     * Creates indentation of the passed size at the given level.
     *
     * @param size
     *         the size of indentation (typically 2 or 4) of
     * @param level
     *         the level of indentation the code block to be generated
     */
    private Indent(int size, int level) {
        checkArgument(size >= 0, "Size must be non-negative. Passed: %s.", size);
        checkArgument(level >= 0, "Level must be non-negative. Passed: %s.", level);
        this.size = size;
        this.level = level;
    }

    private Indent(int size) {
        this(size, 1);
    }

    /**
     * Creates an instance for non-negative number of space characters.
     */
    public static Indent of(int spaces) {
        checkArgument(spaces >= 0);
        if (spaces == 4) {
            return of4();
        }
        if (spaces == 2) {
            return of2();
        }
        return new Indent(spaces);
    }

    /**
     * Obtains the indent with two spaces.
     */
    public static Indent of2() {
        return TWO;
    }

    /**
     * Obtains the indent with four spaces.
     */
    public static Indent of4() {
        return FOUR;
    }

    public Indent at(int level) {
        checkArgument(level >=0);
        return new Indent(this.size, level);
    }

    /**
     * Obtains the size of the indentation.
     */
    public int size() {
        return size;
    }

    /**
     * Obtains the level of the indentation.
     */
    public int level() {
        return level;
    }

    /**
     * Obtains an instance shifted to the right by one level.
     */
    public Indent shiftedRight() {
        return new Indent(size, level + 1);
    }

    /**
     * Obtains an instance shifted to the left by one level.
     *
     * @throws IllegalStateException
     *          if this indentation is already at the zero column
     */
    public Indent shiftedLeft() {
        checkState(level > 0, "Already at zero. Cannot shift to the left more.");
        return new Indent(size, level - 1);
    }

    /**
     * Obtains an new indent shifted to the this one by the passed number of levels.
     *
     * <p>A new level of indentation must be non-negative.
     */
    Indent shifted(int delta) {
        if (delta == 0) {
            return this;
        }
        var requested = level + delta;
        checkArgument(requested >= 0,
                      "Cannot indent to the left more (`%s`)." +
                              " Current indentation: `%s`." +
                              " Requested delta: `%s`.",
                      requested, level, delta
        );
        return new Indent(size, requested);
    }

    /**
     * Obtains the text of the total indentation with this {@link #size()} at
     * the current {@link #level()}.
     */
    @Override
    public String text() {
        var text = SPACE.repeat(size * level);
        return text;
    }

    @Override
    public String toString() {
        return text();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        var other = (Indent) o;
        return size == other.size && level == other.level;
    }

    @Override
    public int hashCode() {
        var result = size;
        result = 31 * result + level;
        return result;
    }
}
