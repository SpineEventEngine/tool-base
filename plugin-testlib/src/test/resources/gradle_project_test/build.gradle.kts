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

val enclosingRootDir: String by extra

apply(plugin = "java")
// NOTE: this file is copied from the root project in the test setup.
apply(from = "$rootDir/test-env.gradle")
apply(from = "$enclosingRootDir/version.gradle.kts")

// This comment has a token named @TEST_TOKEN@ which should be replaced.
// It is used in `GradleProjectTest`.
