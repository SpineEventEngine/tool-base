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

package io.spine.tools.version

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.spine.tools.jvm.jar.KManifest
import io.spine.tools.meta.ArtifactMeta
import io.spine.tools.meta.Dependencies
import io.spine.tools.meta.MavenArtifact
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`Version` should")
class VersionSpec {

    @Nested
    @DisplayName("construct with")
    inner class Construction {

        @Test
        fun `major, minor, and patch versions`() {
            val version = Version(1, 2, 3)
            version.let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe null
                it.buildMetadata shouldBe null
            }
        }

        @Test
        fun `pre-release identifier`() {
            val version = Version(1, 2, 3, "alpha")
            version.let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe "alpha"
                it.buildMetadata shouldBe null
            }
        }

        @Test
        fun `build metadata`() {
            val version = Version(1, 2, 3, null, "build.123")
            version.let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe null
                it.buildMetadata shouldBe "build.123"
            }
        }

        @Test
        fun `pre-release and build metadata`() {
            val version = Version(1, 2, 3, "beta", "build.456")
            version.let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe "beta"
                it.buildMetadata shouldBe "build.456"
            }
        }
    }

    @Nested
    @DisplayName("calculate value as string with")
    inner class ValueCalculation {

        @Test
        fun `major, minor, and patch versions`() {
            val version = Version(1, 2, 3)
            version.value shouldBe "1.2.3"
        }

        @Test
        fun `pre-release identifier`() {
            val version = Version(1, 2, 3, "alpha")
            version.value shouldBe "1.2.3-alpha"
        }

        @Test
        fun `build metadata`() {
            val version = Version(1, 2, 3, null, "build.123")
            version.value shouldBe "1.2.3+build.123"
        }

        @Test
        fun `pre-release and build metadata`() {
            val version = Version(1, 2, 3, "beta", "build.456")
            version.value shouldBe "1.2.3-beta+build.456"
        }
    }

    @Test
    fun ` provide 'toString' returning 'value'`() {
        val simpleVersion = Version(1, 2, 3)
        simpleVersion.toString() shouldBe simpleVersion.value

        val preReleaseVersion = Version(1, 2, 3, "alpha")
        preReleaseVersion.toString() shouldBe preReleaseVersion.value

        val buildMetadataVersion = Version(1, 2, 3, null, "build.123")
        buildMetadataVersion.toString() shouldBe buildMetadataVersion.value

        val fullVersion = Version(1, 2, 3, "beta", "build.456")
        fullVersion.toString() shouldBe fullVersion.value
    }

    @Nested
    @DisplayName("parse from string")
    inner class Parsing {

        @Test
        fun `simple version`() {
            Version.parse("1.2.3").let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe null
                it.buildMetadata shouldBe null
            }
        }

        @Test
        fun `version with pre-release`() {
            Version.parse("1.2.3-alpha").let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe "alpha"
                it.buildMetadata shouldBe null
            }
        }

        @Test
        fun `version with build metadata`() {
            Version.parse("1.2.3+build.123").let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe null
                it.buildMetadata shouldBe "build.123"
            }
        }

        @Test
        fun `version with pre-release and build metadata`() {
            Version.parse("1.2.3-beta+build.456").let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe "beta"
                it.buildMetadata shouldBe "build.456"
            }
        }

        @Test
        fun `complex pre-release identifiers`() {
            Version.parse("1.2.3-alpha.1.beta.2").let {
                it.major shouldBe 1
                it.minor shouldBe 2
                it.patch shouldBe 3
                it.preRelease shouldBe "alpha.1.beta.2"
                it.buildMetadata shouldBe null
            }
        }

        @Test
        fun `throw on invalid version format`() {
            shouldThrow<IllegalStateException> {
                Version.parse("invalid")
            }

            shouldThrow<IllegalStateException> {
                Version.parse("1.2")
            }

            shouldThrow<IllegalStateException> {
                Version.parse("1.a.3")
            }
        }

        @Test
        fun `ignore extra segments beyond major, minor, and patch`() {
            val version = Version.parse("1.2.3.4")
            version.major shouldBe 1
            version.minor shouldBe 2
            version.patch shouldBe 3
        }
    }

    @Nested
    @DisplayName("detect snapshot versions")
    inner class SnapshotDetection {

        @Suppress("LongParameterList")
        private fun assertIsSnapshot(
            major: Int = 1,
            minor: Int = 2,
            patch: Int = 3,
            preRelease: String? = null,
            buildMetadata: String? = null,
            expected: Boolean
        ) {
            Version(major, minor, patch, preRelease, buildMetadata).isSnapshot shouldBe expected
        }

        @Test
        fun `when pre-release contains 'snapshot'`() {
            assertIsSnapshot(preRelease = "snapshot", expected = true)
            assertIsSnapshot(preRelease = "SNAPSHOT", expected = true)
            assertIsSnapshot(preRelease = "Snapshot", expected = true)
            assertIsSnapshot(preRelease = "alpha-snapshot", expected = true)
            assertIsSnapshot(preRelease = "alpha.SNAPSHOT", expected = true)
        }

        @Test
        fun `when build metadata contains 'snapshot'`() {
            assertIsSnapshot(buildMetadata = "snapshot", expected = true)
            assertIsSnapshot(buildMetadata = "SNAPSHOT", expected = true)
            assertIsSnapshot(buildMetadata = "Snapshot", expected = true)
            assertIsSnapshot(buildMetadata = "build.snapshot", expected = true)
            assertIsSnapshot(buildMetadata = "build.SNAPSHOT", expected = true)
        }

        @Test
        fun `when both pre-release and build metadata contain 'snapshot'`() {
            assertIsSnapshot(
                preRelease = "snapshot", buildMetadata = "build.snapshot",
                expected = true
            )
            assertIsSnapshot(preRelease = "SNAPSHOT", buildMetadata = "build", expected = true)
            assertIsSnapshot(preRelease = "alpha", buildMetadata = "SNAPSHOT", expected = true)
        }

        @Test
        fun `return 'false' when neither pre-release nor build metadata contain 'snapshot'`() {
            assertIsSnapshot(expected = false)
            assertIsSnapshot(preRelease = "alpha", expected = false)
            assertIsSnapshot(buildMetadata = "build", expected = false)
            assertIsSnapshot(preRelease = "beta", buildMetadata = "build", expected = false)
        }
    }

    @Nested
    @DisplayName("load")
    inner class Loading {

        @Test
        fun `from the manifest of a class`() {
            val cls = KManifest::class.java
            val expected = Version.parse(KManifest.load(cls).implementationVersion!!)

            Version.fromManifestOf(cls) shouldBe expected
        }

        @Test
        fun `from artifact metadata`() {
            val artifact = MavenArtifact("io.spine.tools", "tool-base", "1.2.3")
            val meta = ArtifactMeta(artifact, Dependencies(emptyList()))

            Version.fromArtifactMeta(meta) shouldBe Version(1, 2, 3)
        }
    }

    @Nested
    @DisplayName("compare versions")
    inner class Comparison {

        @Test
        fun `by major version`() {
            Version(2, 0, 0) shouldBe Version(2, 0, 0)
            Version(1, 0, 0) shouldBe Version(1, 0, 0)

            (Version(2, 0, 0) > Version(1, 0, 0)) shouldBe true
            (Version(1, 0, 0) < Version(2, 0, 0)) shouldBe true
        }

        @Test
        fun `by minor version when major is equal`() {
            Version(1, 2, 0) shouldBe Version(1, 2, 0)

            (Version(1, 2, 0) > Version(1, 1, 0)) shouldBe true
            (Version(1, 1, 0) < Version(1, 2, 0)) shouldBe true
        }

        @Test
        fun `by patch version when major and minor are equal`() {
            Version(1, 2, 3) shouldBe Version(1, 2, 3)

            (Version(1, 2, 3) > Version(1, 2, 2)) shouldBe true
            (Version(1, 2, 2) < Version(1, 2, 3)) shouldBe true
        }

        @Test
        fun `pre-release has lower precedence than normal version`() {
            (Version(1, 2, 3) > Version(1, 2, 3, "alpha")) shouldBe true
            (Version(1, 2, 3, "alpha") < Version(1, 2, 3)) shouldBe true
        }

        @Test
        fun `pre-release identifiers by numeric value`() {
            (Version(1, 2, 3, "alpha.2") > Version(1, 2, 3, "alpha.1")) shouldBe true
            (Version(1, 2, 3, "alpha.1") < Version(1, 2, 3, "alpha.2")) shouldBe true
        }

        @Test
        fun `pre-release identifiers lexically`() {
            (Version(1, 2, 3, "beta") > Version(1, 2, 3, "alpha")) shouldBe true
            (Version(1, 2, 3, "alpha") < Version(1, 2, 3, "beta")) shouldBe true
        }

        @Test
        fun `numeric identifiers have lower precedence than non-numeric`() {
            (Version(1, 2, 3, "alpha.beta") > Version(1, 2, 3, "alpha.1")) shouldBe true
            (Version(1, 2, 3, "alpha.1") < Version(1, 2, 3, "alpha.beta")) shouldBe true
        }

        @Test
        fun `longer set of pre-release identifiers has higher precedence`() {
            (Version(1, 2, 3, "alpha.beta.1") > Version(1, 2, 3, "alpha.beta")) shouldBe true
            (Version(1, 2, 3, "alpha.beta") < Version(1, 2, 3, "alpha.beta.1")) shouldBe true
        }

        @Test
        fun `build metadata does not affect precedence`() {
            // Use compareTo instead of equality since data class equality includes all fields.
            Version(1, 2, 3, null, "build.1").compareTo(
                Version(1, 2, 3, null, "build.2")
            ) shouldBe 0
            Version(1, 2, 3, "alpha", "build.1").compareTo(
                Version(1, 2, 3, "alpha", "build.2")
            ) shouldBe 0
        }
    }
}
