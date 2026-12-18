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

package io.spine.tools.gradle;

import io.spine.code.proto.FileSet;
import io.spine.logging.WithLogging;
import io.spine.tools.code.Indent;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.gradle.api.Action;
import org.gradle.api.Project;
import org.gradle.api.Task;

import java.io.File;
import java.util.function.Supplier;

import static io.spine.tools.fs.Paths.toAbsoluteFile;

/**
 * Abstract base for code generation actions.
 */
public abstract class CodeGenerationAction implements Action<Task>, WithLogging {

    /**
     * Source Gradle project.
     */
    private final Project project;

    /**
     * The supplier of Protobuf files to process.
     */
    private final Supplier<FileSet> protoFiles;

    /**
     * Obtains an absolute path to the folder, serving as a target
     * for the generation for the given scope.
     */
    private final Supplier<String> targetDirPath;

    /**
     * Obtains an absolute path to the folder, containing the {@code .proto} files for
     * the given scope.
     */
    private final Supplier<String> protoSrcDirPath;

    /**
     * Target directory for code generation.
     */
    private @MonotonicNonNull File targetDir;

    /**
     * Indentation for the generated code.
     */
    private @MonotonicNonNull Indent indent;

    /**
     * Creates a new instance.
     *
     * @param project
     *         the project for which we generated the code
     * @param files
     *         the supplier of the Protobuf files, which (as other suppliers passed
     *         to the constructor) is dynamically evaluated when the task is executed
     * @param targetDirPath
     *         the supplier of the path of the directory for the generated sources
     * @param protoSrcDirPath
     *         the supplier of the path of the directory with {@code .proto} files
     */
    protected CodeGenerationAction(Project project,
                                   Supplier<FileSet> files,
                                   Supplier<String> targetDirPath,
                                   Supplier<String> protoSrcDirPath) {
        this.project = project;
        this.protoFiles = files;
        this.targetDirPath = targetDirPath;
        this.protoSrcDirPath = protoSrcDirPath;
    }

    /**
     * Obtains indentation to be used for code generation.
     */
    protected final Indent indent() {
        if (indent == null) {
            indent = getIndent(project);
        }
        return indent;
    }

    /**
     * Obtains indentation configuration from the project.
     */
    protected abstract Indent getIndent(Project project);

    /**
     * Obtains the project for which the code is generated.
     */
    protected final Project project() {
        return project;
    }

    /**
     * Obtains the Protobuf files to be processed.
     */
    protected final Supplier<FileSet> protoFiles() {
        return protoFiles;
    }

    /**
     * Obtains directory with source proto files.
     */
    protected final File protoSrcDir() {
        return toAbsoluteFile(protoSrcDirPath);
    }

    /**
     * Obtains directory under which the generated source will be placed.
     */
    protected final File targetDir() {
        if (targetDir == null) {
            targetDir = toAbsoluteFile(targetDirPath);
        }
        return targetDir;
    }
}
