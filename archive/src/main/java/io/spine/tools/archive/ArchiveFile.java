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

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.util.Exceptions.illegalStateWithCauseOf;

/**
 * Representation of an archive file contents.
 *
 * <p>The file represented by an instance of this type is of one of the {@link ArchiveExtension}s,
 * i.e. a ZIP or a JAR.
 */
@Internal
public final class ArchiveFile {

    private final File file;

    private ArchiveFile(File file) {
        this.file = file;
    }

    /**
     * Wraps the given {@code File} into an {@code ArchiveFile}.
     *
     * <p>If the file does not exist or is not an archive, an {@code IllegalArgumentException}
     * is thrown.
     *
     * <p>A file may be considered an archive if it has one of {@link ArchiveExtension}s.
     *
     * @param file
     *         the archive file
     * @return new instance
     */
    public static ArchiveFile from(File file) {
        checkArchive(file);
        return new ArchiveFile(file);
    }

    private static void checkArchive(File file) {
        checkNotNull(file);
        checkArgument(file.exists(), "Archive file %s does not exist.", file);
        checkArgument(isArchive(file),
                      "An archive file must have one of extensions: %s. Encountered file: %s.",
                      Arrays.toString(ArchiveExtension.values()), file);
    }

    /**
     * Finds a ZIP entry with the given name according to {@code ZipEntry.getName()}.
     *
     * @param fileExtension
     *         file extension to look for; must start with a dot ({@code .})
     * @return the found entry or {@code Optional.empty()} if there is no such entry in this archive
     */
    public Collection<ArchiveEntry> findByExtension(String fileExtension) {
        checkNotNull(fileExtension);
        try (var open = EntryLookup.open(this)) {
            return open.findByExtension(fileExtension);
        } catch (IOException e) {
            throw illegalStateWithCauseOf(e);
        }
    }

    /**
     * Opens an {@code InputStream} from this file.
     *
     * <p>It is a responsibility of the client to close the stream when it is no longer needed.
     *
     * @return a buffered stream of the archive content
     */
    InputStream open() {
        try {
            return new BufferedInputStream(new FileInputStream(file));
        } catch (FileNotFoundException e) {
            throw illegalStateWithCauseOf(e);
        }
    }

    /**
     * Defines if the given file is acknowledged as an archive or not.
     *
     * @param file
     *         file to check
     * @return {@code true} if the file is an archive, {@code false} otherwise
     */
    public static boolean isArchive(File file) {
        return ArchiveExtension.anyMatch(file);
    }
}
