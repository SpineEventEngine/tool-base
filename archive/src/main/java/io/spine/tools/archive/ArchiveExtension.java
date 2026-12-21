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

package io.spine.tools.archive;

import io.spine.annotation.Internal;

import java.io.File;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static java.lang.String.format;
import static java.util.regex.Pattern.CASE_INSENSITIVE;
import static java.util.regex.Pattern.compile;

/**
 * The enumeration of acknowledged archive file extensions.
 */
@Internal
enum ArchiveExtension {

    ZIP("zip"),
    JAR("jar");

    private final Pattern pattern;

    ArchiveExtension(String extensionName) {
        var regex = format("^.*\\.%s$", extensionName);
        this.pattern = compile(regex, CASE_INSENSITIVE);
    }

    /**
     * Matches the given file to the extensions.
     *
     * @return {@code true} if the file is a ZIP archive, {@code false} otherwise
     */
    static boolean anyMatch(File file) {
        var matchingExtension = Stream.of(values())
                                      .filter(ext -> ext.matchesFile(file))
                                      .findAny();
        return matchingExtension.isPresent();
    }

    private boolean matchesFile(File file) {
        var name = file.getName();
        var matcher = pattern.matcher(name);
        var matches = matcher.matches();
        return matches;
    }
}
