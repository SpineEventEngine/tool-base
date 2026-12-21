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

import com.google.errorprone.annotations.Immutable;

import java.io.File;
import java.nio.file.Path;

import static io.spine.tools.fs.DirectoryName.dotSpine;

/**
 * This class represents a default directory structure for a Spine-based project of any language.
 *
 * <p>The descendants of the class contain the language-specific project structures.
 *
 * <p>The {@code DefaultProject} helps to resolve names of the directories and files under the
 * project directory. It is expected that for most projects, the default values of paths
 * remain unchanged.
 */
@Immutable
public abstract class DefaultPaths extends AbstractDirectory {

    /**
     * Creates a new instance taking the passed project root.
     */
    public DefaultPaths(Path projectDir) {
        super(projectDir);
    }

    /**
     * Obtains the root directory of the project.
     */
    public AbstractDirectory projectDir() {
        return this;
    }

    /**
     * Obtains the {@code build} directory of the project.
     */
    public BuildRoot buildRoot() {
        return BuildRoot.of(this);
    }

    /**
     * Obtains the directory for temporary Spine build artifacts.
     *
     * <p>Spine Gradle tasks may write some temporary files into this directory.
     *
     * <p>The directory is deleted on {@code :pre-clean"}.
     */
    public File tempArtifacts() {
        var result = new File(path().toFile(), dotSpine.value());
        return result;
    }

    /**
     * Obtains the {@code generated} directory as an immediate subdirectory of
     * the project directory.
     */
    public abstract Generated generated();
}
