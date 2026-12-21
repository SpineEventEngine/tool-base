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

package io.spine.tools.meta

import io.kotest.matchers.shouldBe
import io.spine.testing.TestValues.randomString
import io.spine.tools.meta.MavenArtifact.Companion.PREFIX
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`MavenArtifact` should")
class MavenArtifactSpec {

    @Test
    fun `parse string form`() {
        val coordinates = "io.spine:spine-foo-bar:2.0.0-SNAPSHOT.91"
        val artifact = MavenArtifact.parse("maven:$coordinates")

        artifact.coordinates shouldBe coordinates
    }

    @Test
    fun `require 'maven' prefix when parsing`() {
        val coordinates = "com.example:foo-bar:1.0"
        assertThrows<IllegalArgumentException> { MavenArtifact.parse(coordinates) }

        val parsed = MavenArtifact.parse(PREFIX + coordinates)

        parsed.coordinates shouldBe coordinates
    }

    @Test
    fun `require at least 3 parts in Maven coordinates`() {
        assertThrows<IllegalArgumentException> {
            MavenArtifact.withCoordinates("fiz")
        }
        assertThrows<IllegalArgumentException> {
            MavenArtifact.withCoordinates("fiz:baz")
        }

        assertThrows<IllegalArgumentException> {
            MavenArtifact.withCoordinates(":baz:bar")
        }

        assertThrows<IllegalArgumentException> {
            MavenArtifact.withCoordinates("fiz::bar")
        }

        assertThrows<IllegalArgumentException> {
            MavenArtifact.withCoordinates("fiz:baz:")
        }
    }

    @Test
    fun `expose properties of coordinates`() {
        val group = "io.spine"
        val name = "tool-base"
        val version = "2.0.0"

        val ma = MavenArtifact.withCoordinates("$group:$name:$version")

        ma.group shouldBe group
        ma.name shouldBe name
        ma.version shouldBe version
    }

    @Test
    fun `have string form with protocol prefix`() {
        val group = randomString()
        val name = randomString()
        val version = randomString()

        val coordinates = "$group:$name:$version"
        val ma = MavenArtifact.withCoordinates(coordinates)

        ma.toString() shouldBe "$PREFIX$coordinates"
    }

    @Test
    fun `support 'classifier'`() {
        val group = randomString()
        val name = randomString()
        val version = randomString()
        val classifier = randomString()

        val coordinates = "$group:$name:$version:$classifier"
        val ma = MavenArtifact.withCoordinates(coordinates)

        ma.group shouldBe group
        ma.name shouldBe name
        ma.version shouldBe version
        ma.classifier shouldBe classifier
        ma.extension shouldBe null

        ma.coordinates shouldBe coordinates
        ma.toString() shouldBe "$PREFIX$coordinates"
    }

    @Test
    fun `support 'extension'`() {
        val group = randomString()
        val name = randomString()
        val version = randomString()
        val extension = randomString()

        val coordinates = "$group:$name:$version@$extension"
        val ma = MavenArtifact.withCoordinates(coordinates)

        ma.group shouldBe group
        ma.name shouldBe name
        ma.version shouldBe version
        ma.classifier shouldBe null
        ma.extension shouldBe extension

        ma.coordinates shouldBe coordinates
        ma.toString() shouldBe "$PREFIX$coordinates"
    }

    @Test
    fun `support both 'classifier' and 'extension'`() {
        val group = randomString()
        val name = randomString()
        val version = randomString()
        val classifier = randomString()
        val extension = randomString()

        val coordinates = "$group:$name:$version:$classifier@$extension"
        val ma = MavenArtifact.withCoordinates(coordinates)

        ma.group shouldBe group
        ma.name shouldBe name
        ma.version shouldBe version
        ma.classifier shouldBe classifier
        ma.extension shouldBe extension

        ma.coordinates shouldBe coordinates
        ma.toString() shouldBe "$PREFIX$coordinates"
    }

    @Test
    fun `have module property calculated from group and name`() {
        val group = randomString()
        val name = randomString()
        val version = randomString()

        val ma = MavenArtifact(group, name, version)
        val expectedModule = Module(group, name)

        ma.module shouldBe expectedModule
    }

    @Test
    fun `print a file-safe identifier separating parts with underscores`() {
        val ma = MavenArtifact("io.spine", "tool-base", "2.0.0", "tests", "jar")

        ma.fileSafeId() shouldBe "io.spine_tool-base_2.0.0_tests_jar"
    }

    @Test
    fun `compare artifacts by coordinates`() {
        val a = MavenArtifact("io.spine", "aaa", "1.0.0")
        val b = MavenArtifact("io.spine", "bbb", "1.0.0")

        (a.compareTo(b) < 0) shouldBe true
        (b.compareTo(a) > 0) shouldBe true
        a.compareTo(MavenArtifact("io.spine", "aaa", "1.0.0")) shouldBe 0
    }
}
