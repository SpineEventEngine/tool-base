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

package io.spine.tools.psi.java

import com.intellij.util.io.URLUtil.JAR_SEPARATOR
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`JrtFileSystem` should")
internal class JrtFileSystemSpec {

    private val fileSystem = JrtFileSystem()
    private val jdkHome: String = System.getProperty("java.home")

    private fun jrtPath(inImage: String) = "$jdkHome$JAR_SEPARATOR$inImage"

    @Test
    fun `expose the JRT protocol`() {
        fileSystem.protocol shouldBe "jrt"
    }

    @Test
    fun `split a path into the JDK home and the in-image path`() {
        val (home, inImage) = JrtFileSystem.splitPath(jrtPath("java.base/module-info.class"))

        home shouldBe jdkHome
        inImage shouldBe "java.base/module-info.class"
    }

    @Test
    fun `reject a path without a separator`() {
        assertThrows<IllegalStateException> {
            JrtFileSystem.splitPath("no-separator-here")
        }
    }

    @Test
    fun `return 'null' for a non-existing JDK home`() {
        fileSystem.findFileByPath("/no/such/jdk${JAR_SEPARATOR}java.base") shouldBe null
    }

    @Test
    fun `find the root of the image`() {
        val root = fileSystem.findFileByPath(jrtPath(""))

        root.shouldNotBeNull()
        root.let {
            it.isDirectory shouldBe true
            it.isWritable shouldBe false
            it.isValid shouldBe true
            it.parent shouldBe null
            it.fileSystem shouldBe fileSystem
            it.children.isNotEmpty() shouldBe true
        }
    }

    @Test
    fun `refresh without effect and find the file again`() {
        fileSystem.refresh(false)
        val found = fileSystem.refreshAndFindFileByPath(jrtPath(""))
        found.shouldNotBeNull()
    }

    @Test
    fun `clear the cached roots`() {
        fileSystem.findFileByPath(jrtPath("")).shouldNotBeNull()
        fileSystem.clearRoots()
        fileSystem.findFileByPath(jrtPath("")).shouldNotBeNull()
    }

    @Test
    fun `expose a class file as a virtual file`() {
        val classFile = fileSystem.findFileByPath(jrtPath("modules/java.base/module-info.class"))

        classFile.shouldNotBeNull()
        classFile.let {
            it.name shouldBe "module-info.class"
            it.path shouldContain "java.base"
            it.isDirectory shouldBe false
            it.parent.shouldNotBeNull()
            (it.length > 0) shouldBe true
            (it.timeStamp >= 0) shouldBe true
            it.modificationStamp shouldBe 0
            it.contentsToByteArray().isNotEmpty() shouldBe true
            (it.inputStream.use { stream -> stream.read() } >= 0) shouldBe true
        }
    }

    @Test
    fun `reject writing to a virtual file`() {
        val classFile = fileSystem.findFileByPath(jrtPath("modules/java.base/module-info.class"))
        classFile.shouldNotBeNull()

        assertThrows<UnsupportedOperationException> {
            classFile.getOutputStream(this, 0L, 0L)
        }
    }

    @Test
    fun `refresh a virtual file without effect`() {
        val classFile = fileSystem.findFileByPath(jrtPath("modules/java.base/module-info.class"))
        classFile.shouldNotBeNull()

        classFile.refresh(false, false, null)
        classFile.isValid shouldBe true
    }

    @Test
    fun `support equality of virtual files`() {
        val first = fileSystem.findFileByPath(jrtPath("modules/java.base/module-info.class"))
        val second = fileSystem.findFileByPath(jrtPath("modules/java.base/module-info.class"))

        first.shouldNotBeNull()
        second.shouldNotBeNull()
        (first == second) shouldBe true
        first.hashCode() shouldBe second.hashCode()
    }
}
