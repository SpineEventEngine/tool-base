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

package io.spine.tools.gradle.testing;

import com.google.common.collect.ImmutableSet;
import io.spine.tools.gradle.GeneratedSourceRoot;
import io.spine.tools.gradle.project.SourceSuperset;

import java.nio.file.Path;
import java.util.Set;

import static com.google.common.collect.Sets.newHashSet;

/**
 * A memoizing test-only implementation of {@link SourceSuperset}.
 */
public final class MemoizingSourceSuperset implements SourceSuperset {

    private final Set<Path> javaSourceDirs = newHashSet();

    @Override
    public void register(GeneratedSourceRoot directory) {
        javaSourceDirs.add(directory.path());
    }

    public ImmutableSet<Path> javaSourceDirs() {
        return ImmutableSet.copyOf(javaSourceDirs);
    }
}
