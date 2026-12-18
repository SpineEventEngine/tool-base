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

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import io.spine.value.StringTypeValue;

import java.io.Serial;
import java.nio.file.Path;
import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * A path to a file used in an import statement.
 */
@SuppressWarnings("ComparableImplementedButEqualsNotOverridden") // provided by parent class.
public final class FileReference extends StringTypeValue implements Comparable<FileReference> {

    @Serial
    private static final long serialVersionUID = 0L;
    /** The path separator used in JavaScript-like imports. Not platform-dependant. */
    private static final String IMPORT_PATH_SEPARATOR = "/";
    private static final String PARENT_DIR = ".." + IMPORT_PATH_SEPARATOR;
    private static final String CURRENT_DIR = '.' + IMPORT_PATH_SEPARATOR;

    private FileReference(String value) {
        super(value);
    }

    /**
     * Creates a new instance using the passed path.
     */
    public static FileReference of(String path) {
        checkNotEmptyOrBlank(path);
        return new FileReference(path);
    }

    /**
     * Creates a new instance using the passed file path.
     *
     * <p>The path elements are joined with the platform-independent
     * {@linkplain #IMPORT_PATH_SEPARATOR import separator} rather than via
     * {@link Path#toString()}, which would emit the platform separator
     * (backslashes on Windows) and break reference matching.
     */
    public static FileReference of(Path path) {
        checkNotNull(path);
        var reference = new StringBuilder();
        for (var i = 0; i < path.getNameCount(); i++) {
            if (i > 0) {
                reference.append(IMPORT_PATH_SEPARATOR);
            }
            reference.append(path.getName(i));
        }
        return of(reference.toString());
    }

    /**
     * Obtains the splitter by {@linkplain FileReference#separator() separator}.
     */
    public static Splitter splitter() {
        return Splitter.on(separator());
    }

    /**
     * Obtains a joiner on {@linkplain FileReference#separator() separator}.
     */
    static Joiner joiner() {
        return Joiner.on(separator());
    }

    /**
     * Obtains the name of the imported file skipping the path to it.
     */
    public String fileName() {
        var elements = elements();
        var fileName = elements.get(elements.size() - 1);
        return fileName;
    }

    /**
     * Obtains the directory used in the path.
     *
     * @return the directory path omitting relative path
     */
    public DirectoryReference directory() {
        var nonRelativePath = withoutRelative();
        var fileNameSeparator = nonRelativePath.lastIndexOf(IMPORT_PATH_SEPARATOR);
        if (fileNameSeparator < 0) {
            return DirectoryReference.currentDir();
        } else {
            var directory = nonRelativePath.substring(0, fileNameSeparator);
            return DirectoryReference.of(directory);
        }
    }

    /**
     * Tells if the path is relative.
     *
     * @return {@code true} if the path starts with the current or parent directory reference
     */
    public boolean isRelative() {
        var result = isRelativeToParent() || isRelativeToCurrent();
        return result;
    }

    /**
     * Obtains the elements of this file reference.
     */
    public List<String> elements() {
        var elements = splitter().split(value());
        return ImmutableList.copyOf(elements);
    }

    private String withoutRelative() {
        var result = value();
        if (result.startsWith(CURRENT_DIR)) {
            result = result.substring(CURRENT_DIR.length());
        }
        while (result.startsWith(PARENT_DIR)) {
            result = result.substring(PARENT_DIR.length());
        }
        return result;
    }

    private boolean isRelativeToParent() {
        return value().startsWith(parentDirectory());
    }

    private boolean isRelativeToCurrent() {
        return value().startsWith(currentDirectory());
    }

    /**
     * Obtains the separator used in JavaScript-like imports.
     */
    public static String separator() {
        return IMPORT_PATH_SEPARATOR;
    }

    /**
     * Obtains the string used to reference the parent directory in imports.
     */
    public static String parentDirectory() {
        return PARENT_DIR;
    }

    /**
     * Obtains the string used to reference the current directory in imports.
     */
    public static String currentDirectory() {
        return CURRENT_DIR;
    }

    @Override
    public int compareTo(FileReference o) {
        return value().compareTo(o.value());
    }
}
