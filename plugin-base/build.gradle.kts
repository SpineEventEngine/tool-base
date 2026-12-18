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

import io.spine.dependency.lib.Kotlin
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Logging

plugins {
    module
}

dependencies {
    compileOnlyApi(gradleApi())
    compileOnlyApi(Protobuf.GradlePlugin.lib)
    compileOnlyApi(Kotlin.GradlePlugin.api)
    api(project(":jvm-tools"))

    // `GeneratedSourceRoot` and `GeneratedSourceSet` extend `AbstractDirectory`.
    api(project(":fs"))

    // `SourceSetName` appears in the signatures of `JavaConfigurationName`
    // and the `SourceSet.named` extension.
    api(project(":code"))
    compileOnly(gradleKotlinDsl())
    implementation(Logging.lib)

    testImplementation(project(":plugin-testlib"))
    testImplementation(Protobuf.GradlePlugin.lib)
}

kotlin {
    explicitApi()
}
