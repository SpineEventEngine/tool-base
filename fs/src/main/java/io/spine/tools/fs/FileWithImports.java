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
import io.spine.code.fs.AbstractSourceFile;

import java.nio.file.Path;

/**
 * A source code file containing import statements that may need to
 * be {@linkplain #resolveImports(Path, ExternalModules) resolved}.
 */
public abstract class FileWithImports extends AbstractSourceFile {

    protected FileWithImports(Path path) {
        super(path);
    }

    /**
     * Resolves the relative imports in the file into absolute ones with the given modules.
     */
    public void resolveImports(Path generatedRoot, ExternalModules modules) {
        load();
        ImmutableList.Builder<String> newLines = ImmutableList.builder();
        for (var line : lines()) {
            if (isImport(line)) {
                var resolved = resolveImport(line, generatedRoot, modules);
                newLines.add(resolved);
            } else {
                newLines.add(line);
            }
        }
        update(newLines.build());
        store();
    }

    /**
     * Tests if the passed line contains an import statement.
     */
    protected abstract boolean isImport(String line);

    /**
     * Transforms the import statement of the passed line updating the imported file
     * reference in relation to the passed root directory and external modules.
     */
    protected abstract
    String resolveImport(String line, Path generatedRoot, ExternalModules modules);
}
