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
import com.google.common.collect.Ordering;
import com.google.errorprone.annotations.Immutable;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import static com.google.common.base.Preconditions.checkState;
import static io.spine.tools.fs.FileReference.joiner;
import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * An external library module used in a project.
 *
 * <p>An external module is typically provided by a package manager, such as NPM or Pub.
 */
@Immutable
public final class ExternalModule {

    private final String name;
    private final ImmutableList<DirectoryPattern> directories;

    /**
     * Creates a new instance.
     *
     * @param name
     *         the name of the module
     * @param directories
     *         patterns of directories provided by the module
     */
    public ExternalModule(String name, Collection<DirectoryPattern> directories) {
        this.name = checkNotEmptyOrBlank(name);
        this.directories = Ordering.natural().immutableSortedCopy(directories);
    }

    /**
     * Obtains the file reference within this module.
     *
     * @param file
     *         the relative file reference
     * @return the file reference in this module
     * @throws IllegalStateException
     *         if the file is not provided by the module
     */
    public FileReference fileInModule(FileReference file) {
        var matchingDirectory = matchingDirectory(file);
        checkState(matchingDirectory.isPresent());
        var directory = matchingDirectory.get()
                                         .transform(file.directory());
        var fileName = file.fileName();
        var path = joiner().join(name, directory, fileName);
        return FileReference.of(path);
    }

    /**
     * Checks if the module provides the referenced file.
     *
     * @param file
     *         the file to check
     * @return {@code true} if the module provides the file
     */
    public boolean provides(FileReference file) {
        var result = matchingDirectory(file).isPresent();
        return result;
    }

    /**
     * Obtains the name of the module.
     */
    public String name() {
        return name;
    }

    private Optional<DirectoryPattern> matchingDirectory(FileReference file) {
        var directory = file.directory();
        for (var pattern : directories) {
            if (pattern.matches(directory)) {
                return Optional.of(pattern);
            }
        }
        return Optional.empty();
    }

    /**
     * <a href="https://github.com/SpineEventEngine/web">The Spine Web</a> module.
     */
    public static ExternalModule spineWeb() {
        var patterns = DirectoryPattern.listOf(
                // Directories with handcrafted JS files.
                "client/parser",
                // Directories with standard Protobuf files.
                "proto/google/protobuf/*",
                // Directories with Spine Protobuf files.
                "proto/spine/base/*",
                "proto/spine/change/*",
                "proto/spine/client/*",
                "proto/spine/core/*",
                "proto/spine/net/*",
                "proto/spine/people/*",
                "proto/spine/time/*",
                "proto/spine/ui/*",
                "proto/spine/validate/*",
                "proto/spine/web/*",
                "proto/spine"
        );
        return new ExternalModule("spine-web", patterns);
    }

    /**
     * <a href="https://github.com/SpineEventEngine/users">The Spine Users</a> module.
     */
    public static ExternalModule spineUsers() {
        return new ExternalModule("spine-users", DirectoryPattern.listOf("spine/users/*"));
    }

    /**
     * All the modules in {@link #spineWeb()} and {@link #spineUsers()}.
     */
    public static ImmutableList<ExternalModule> predefinedModules() {
        return ImmutableList.of(spineWeb(), spineUsers());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ExternalModule module)) {
            return false;
        }
        return name.equals(module.name) &&
                directories.equals(module.directories);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, directories);
    }
}
