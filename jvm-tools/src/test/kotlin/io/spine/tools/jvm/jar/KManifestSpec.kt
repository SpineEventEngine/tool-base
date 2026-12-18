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

package io.spine.tools.jvm.jar

import com.google.common.truth.Truth.assertWithMessage
import io.kotest.matchers.Matcher
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNot
import io.kotest.matchers.string.beEmpty
import java.nio.file.Files.createFile
import java.nio.file.Path
import kotlin.io.path.outputStream
import kotlin.io.path.readText
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`KManifest` should")
class KManifestSpec {

    @Test
    fun `load itself from resources`() {
        val cls = KManifest::class.java
        val manifest = KManifest.load(cls)

        val nl = System.lineSeparator()
        val visibleManifests = manifestsVisibleTo(cls).joinToString(nl)
        assertWithMessage(
            "Unable to load correct manifest for the class `${cls.name}`."
                    + " Visible manifests are: $nl"
                    + visibleManifests
        )
            .that(manifest.implementationTitle)
            .isEqualTo("io.spine.tools:jvm-tools")

        manifest.implementationVersion shouldNot beEmpty()
    }

    @Test
    fun `load from a JAR for a class packaged in it`() {
        // Kotest is a binary dependency on the test classpath, so its classes
        // are loaded via a `JarURLConnection`.
        val cls = Matcher::class.java

        val manifest = KManifest.load(cls)

        manifest.toString() shouldNot beEmpty()
    }

    @Test
    fun `print its content to string as if it were a resource file`(@TempDir tmpDir: Path) {
        val cls = KManifest::class.java
        val manifest = KManifest.load(cls)

        val tmpFile = tmpDir.resolve("MANIFEST.MF")
        createFile(tmpFile)
        val stream = tmpFile.outputStream()
        stream.use {
            manifest.impl.write(it)
        }

        manifest.toString() shouldBe tmpFile.readText()
    }
}
