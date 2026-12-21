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

package io.spine.tools.archive

import com.google.common.collect.ImmutableSet
import com.google.common.io.ByteStreams
import io.spine.logging.WithLogging
import io.spine.util.Exceptions
import java.io.Closeable
import java.io.IOException
import java.util.zip.ZipInputStream

/**
 * A process of an entry lookup inside an archive.
 */
internal class EntryLookup private constructor(
    private val stream: ZipInputStream
) : Closeable, WithLogging {

    companion object {

        /**
         * Opens the given archive for a lookup.
         *
         * @return a new instance of `EntryLookup`.
         */
        @JvmStatic
        fun open(archiveFile: ArchiveFile): EntryLookup {
            val stream = ZipInputStream(archiveFile.open())
            return EntryLookup(stream)
        }
    }

    /**
     * Finds entries with the given extension.
     *
     * @param fileExtension The extension of interest.
     * @return entries with the given extension, or empty collection if none found.
     */
    fun findByExtension(fileExtension: String): Collection<ArchiveEntry> {
        try {
            return doFindEntry(fileExtension)
        } catch (e: IOException) {
            throw Exceptions.illegalStateWithCauseOf(e)
        }
    }

    @Throws(IOException::class)
    private fun doFindEntry(fileExtension: String): Collection<ArchiveEntry> {
        val result = ImmutableSet.builder<ArchiveEntry>()
        var entry = stream.getNextEntry()
        while (entry != null) {
            val entryName = entry.getName()
            if (entryName.endsWith(fileExtension)) {
                atDebug.log { "Reading ZIP entry `$entryName`." }
                val read = readEntry()
                result.add(read)
            }
            entry = stream.getNextEntry()
        }
        return result.build()
    }

    @Throws(IOException::class)
    private fun readEntry(): ArchiveEntry {
        // When being read, a `ZipStream` reports to be out of data when the *current entry* is
        // over, not when the whole archive is read.
        val bytes = ByteStreams.toByteArray(stream)
        return ArchiveEntry.of(bytes)
    }

    /**
     * Closes the underlying [ZipInputStream].
     *
     * @throws IOException if `InputStream.close()` throws an `IOException`.
     */
    @Throws(IOException::class)
    override fun close() {
        stream.close()
    }
}
