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

package io.spine.tools.java.fs;

import com.google.errorprone.annotations.Immutable;
import io.spine.annotation.Internal;
import io.spine.tools.fs.AbstractDirectory;
import io.spine.tools.fs.DefaultPaths;
import io.spine.tools.fs.DirectoryName;
import io.spine.tools.fs.Generated;
import io.spine.tools.fs.SourceDir;
import io.spine.tools.fs.Src;

import java.io.File;
import java.nio.file.Path;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A default directory structure for a Spine-based Java project.
 *
 * <p>The project structure is based on the standard Maven/Gradle project conventions, with the
 * following directories under the project root:
 *
 * <ul>
 * <li>{@code src/main} — manually written code production code, with {@code java} and
 * {@code proto} sub-directories.
 *
 * <li>{@code src/test} — the code of tests.
 *
 * <li>{@code generated} — computer-generated code copied from
 *   {@code build/generated/source/proto} and processed by ProtoData.
 * </ul>
 */
@Internal
@Immutable
public final class DefaultJavaPaths extends DefaultPaths {

    private static final String ROOT_NAME = DirectoryName.java.value();

    private DefaultJavaPaths(Path projectDir) {
        super(projectDir);
    }

    public static DefaultJavaPaths at(Path projectDir) {
        checkNotNull(projectDir);
        var result = new DefaultJavaPaths(projectDir);
        return result;
    }

    public static DefaultJavaPaths at(File projectDir) {
        checkNotNull(projectDir);
        return at(projectDir.toPath());
    }

    public Src src() {
        return new Src(projectDir());
    }

    @Override
    public GeneratedJava generated() {
        return new GeneratedJava(projectDir());
    }

    /**
     * The directory with the generated Java code processed by ProtoData.
     */
    public static final class GeneratedJava extends Generated {

        private GeneratedJava(AbstractDirectory projectDir) {
            super(projectDir);
        }

        @Override
        public SourceDir dir(String sourceSetName) {
            return subDir(sourceSetName, ROOT_NAME);
        }
    }
}
