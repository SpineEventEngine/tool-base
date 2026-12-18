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

import io.spine.annotation.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.primitives.Booleans;
import com.google.errorprone.annotations.Immutable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static com.google.common.collect.ImmutableList.toImmutableList;
import static io.spine.tools.fs.FileReference.joiner;
import static io.spine.tools.fs.FileReference.separator;
import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * A pattern to match a directory, or the referenced directory and ones nested into it.
 *
 * <p>For the latter case, the passed value must end with {@link #INCLUDE_NESTED "/*"}.
 * Infix wildcard references are <em>not</em> supported.
 *
 * @see #of(String)
 */
@Immutable
public final class DirectoryPattern implements Comparable<DirectoryPattern> {

    /**
     * The suffix a pattern should have to add nested directories into the reference.
     */
    public static final String INCLUDE_NESTED = "/*";

    private final DirectoryReference directory;
    private final boolean includeNested;

    private DirectoryPattern(DirectoryReference directory, boolean includeNested) {
        this.directory = checkNotNull(directory);
        this.includeNested = includeNested;
    }

    /**
     * Creates a new instance.
     *
     * <p>The following formats are supported:
     * <ul>
     *     <li>The exact directory — {@code foo/bar}.
     *     <li>The directory and all subdirectories — {@code foo/bar/*}.
     * </ul>
     *
     * @param value
     *         the value of the pattern
     * @return a new instance
     */
    public static DirectoryPattern of(String value) {
        checkNotEmptyOrBlank(value);
        ensureNoInfix(value);
        var includeNested = value.endsWith(INCLUDE_NESTED);
        String directory;
        if (includeNested) {
            var nameEndIndex = value.length() - INCLUDE_NESTED.length();
            directory = value.substring(0, nameEndIndex);
        } else {
            directory = value.endsWith(separator())
                        ? value.substring(0, value.length() - separator().length())
                        : value;
        }
        var reference = DirectoryReference.of(directory);
        return new DirectoryPattern(reference, includeNested);
    }

    /**
     * Ensures that {@linkplain #INCLUDE_NESTED nesting} wildcard (if given) is at
     * the end of the passed value.
     */
    private static void ensureNoInfix(String value) {
        if (value.contains(INCLUDE_NESTED)) {
            checkArgument(
                    value.endsWith(INCLUDE_NESTED),
                    "Infix directory patterns are not supported (`%s`).", value
            );
        }
    }

    /**
     * Creates a list of patterns from the passed values.
     */
    public static ImmutableList<DirectoryPattern> listOf(String... values) {
        checkNotNull(values);
        var result = Stream.of(values)
                           .map(DirectoryPattern::of)
                           .collect(toImmutableList());
        return result;
    }

    /**
     * Checks if the pattern matches the specified directory.
     */
    boolean matches(DirectoryReference target) {
        var firstElementMatch = firstMatchIndex(target);
        return firstElementMatch.filter(index -> matches(target, index))
                                .isPresent();
    }

    /**
     * Transforms the directory reference according to the pattern.
     *
     * <p>It may prepend the specified reference with the root directories specified
     * in the pattern. So, for a pattern {@code foo/bar/*}, the directory {@code bar/buzz}
     * is transformed to {@code foo/bar/buzz}.
     *
     * @param origin
     *         the reference to transform
     * @return the updated reference
     */
    DirectoryReference transform(DirectoryReference origin) {
        checkState(matches(origin));
        var firstMatchIndex = firstMatchIndex(origin);
        checkState(firstMatchIndex.isPresent());
        var index = firstMatchIndex.get();
        var missingElements = directory.elements().subList(0, index);
        var resultElements = ImmutableList.<String>builder()
                .addAll(missingElements)
                .addAll(origin.elements())
                .build();
        var result = joiner().join(resultElements);
        return DirectoryReference.of(result);
    }

    private boolean matches(DirectoryReference target, int fromIndex) {
        List<String> patternElements = directory.elements();
        var relevantPattern = patternElements.subList(fromIndex, patternElements.size());
        var targetElements = target.elements();
        if (relevantPattern.size() > targetElements.size()) {
            return false;
        }
        var lastRelevantTarget = includeNested
                                 ? relevantPattern.size()
                                 : targetElements.size();
        var relevantTarget = targetElements.subList(0, lastRelevantTarget);
        return relevantPattern.equals(relevantTarget);
    }

    private Optional<Integer> firstMatchIndex(DirectoryReference target) {
        List<String> patternElements = directory.elements();
        var firstTargetElement = target.elements().get(0);
        var index = patternElements.indexOf(firstTargetElement);
        return index == -1
               ? Optional.empty()
               : Optional.of(index);
    }

    /**
     * Obtains the directory name used in the pattern.
     */
    @VisibleForTesting
    DirectoryReference directoryName() {
        return directory;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DirectoryPattern pattern)) {
            return false;
        }
        return includeNested == pattern.includeNested &&
                directory.equals(pattern.directory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(directory, includeNested);
    }

    @Override
    public int compareTo(DirectoryPattern o) {
        var dirResult = directory.compareTo(o.directory);
        if (dirResult != 0) {
            return dirResult;
        }
        return Booleans.compare(includeNested, o.includeNested);
    }
}
