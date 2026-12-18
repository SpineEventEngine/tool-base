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

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.Immutable;

import java.util.List;
import java.util.Map;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.collect.ImmutableList.toImmutableList;

/**
 * A collection of {@link ExternalModule}s.
 */
@Immutable
public final class ExternalModules {

    private final ImmutableList<ExternalModule> modules;

    /**
     * Creates a new instance with the passed modules.
     */
    public ExternalModules(Iterable<ExternalModule> modules) {
        checkNotNull(modules);
        this.modules = ImmutableList.copyOf(modules);
    }

    /**
     * Creates a new instance with the passed modules.
     */
    public ExternalModules(ExternalModule... modules) {
        this(ImmutableList.copyOf(modules));
    }

    /**
     * Creates an instance from a raw representation from a Gradle extension.
     */
    public ExternalModules(Map<String, List<String>> modules) {
        this(convert(checkNotNull(modules)));
    }

    private static ImmutableList<ExternalModule> convert(Map<String, List<String>> modules) {
        var list = modules.entrySet().stream()
                .map(kv -> new ExternalModule(kv.getKey(), patterns(kv.getValue())))
                .collect(toImmutableList());
        return list;
    }

    private static ImmutableList<DirectoryPattern> patterns(List<String> rawPatterns) {
        return rawPatterns.stream()
                .sorted()
                .map(DirectoryPattern::of)
                .collect(toImmutableList());
    }

    /**
     * Creates a new instance combining modules of this instance with the passed ones.
     */
    public ExternalModules with(Iterable<ExternalModule> newModules) {
        checkNotNull(newModules);
        var combined = ImmutableList.<ExternalModule>builder()
                .addAll(this.modules)
                .addAll(newModules)
                .build();
        return new ExternalModules(combined);
    }

    /**
     * Obtains the modules as a list.
     */
    public ImmutableList<ExternalModule> asList() {
        return modules;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) ||
                ((o instanceof ExternalModules other) && modules.equals(other.modules));
    }

    @Override
    public int hashCode() {
        return modules.hashCode();
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                          .add("modules", modules)
                          .toString();
    }
}
