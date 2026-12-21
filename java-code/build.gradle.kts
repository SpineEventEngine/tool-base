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

import io.spine.dependency.lib.Grpc
import io.spine.dependency.lib.GrpcKotlin
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Base

plugins {
    module
    protobuf
    id("io.spine.descriptor-set-file")
    id("io.spine.generated-sources")
}

description = "Java-specific code generation types and file system layout"

dependencies {
    api(Base.lib)

    // `io.spine.tools.java.fs` specializes the language-neutral file system
    // abstractions of `io.spine.tools.fs`, exposing them in its own API.
    api(project(":fs"))

    testImplementation(project(":code"))?.because("`ClassExtsSpec` uses `Line`.")

    // `SourceFileSpec` maps Protobuf declarations to Java files using the
    // repository-local fixtures.
    testImplementation(project(":fixtures"))
    listOf(
        Grpc.protobuf,
        Grpc.core,
        Grpc.stub,
        GrpcKotlin.stub,
    ).forEach {
        testImplementation(it)
    }
}

configurations {
    all {
        resolutionStrategy {
            Grpc.forceArtifacts(project, this@all, this@resolutionStrategy)
        }
    }
}

protobuf {
    protoc {
        artifact = Protobuf.compiler
    }
}

allowDuplicationInSourcesJar()
