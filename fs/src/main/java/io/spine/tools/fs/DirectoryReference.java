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

import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.Immutable;
import io.spine.value.StringTypeValue;

import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * A reference to a directory.
 *
 * <p>May include parent directories separated by {@linkplain FileReference#separator() slashes},
 * e.g. {@code root/sub}.
 */
@SuppressWarnings("ComparableImplementedButEqualsNotOverridden") // provided by the parent class.
@Immutable
public final class DirectoryReference
        extends StringTypeValue
        implements Comparable<DirectoryReference> {

    private static final long serialVersionUID = 0L;
    private static final DirectoryReference CURRENT = new DirectoryReference("");

    private DirectoryReference(String value) {
        super(value);
    }

    /**
     * Creates a new instance.
     *
     * @param value
     *         the value of the reference
     * @return a new instance
     */
    public static DirectoryReference of(String value) {
        checkNotEmptyOrBlank(value);
        return new DirectoryReference(value);
    }

    /**
     * Obtains the reference to the current directory.
     *
     * <p>The {@linkplain #value() value} of the reference is an empty string, and
     * not {@code "."}, as it may be expected.
     */
    public static DirectoryReference currentDir() {
        return CURRENT;
    }

    /**
     * Obtains all directory names composing this reference.
     */
    public ImmutableList<String> elements() {
        var elements = FileReference.splitter().split(value());
        return ImmutableList.copyOf(elements);
    }

    @Override
    public int compareTo(DirectoryReference o) {
        return value().compareTo(o.value());
    }
}
