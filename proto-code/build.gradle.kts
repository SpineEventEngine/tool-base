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
import io.spine.dependency.local.Logging

plugins {
    module
    protobuf
    id("io.spine.descriptor-set-file")
    id("io.spine.generated-sources")
}

description = "Protobuf-specific types for code generation, descriptor sets, and file layout"

dependencies {
    api(Base.lib)

    // `io.spine.tools.proto.fs.Directory` extends `SourceCodeDirectory`
    // and accepts an `AbstractDirectory` as its parent.
    api(project(":fs"))

    // `FileDescriptorSuperset` reads descriptor sets out of archives.
    // The types stay inside its implementation.
    implementation(project(":archive"))

    implementation(Logging.lib)?.because("`FileDescriptorSuperset` is `WithLogging`.")

    // `DirectorySpec` needs a concrete `AbstractDirectory` to parent the `proto` root.
    testImplementation(project(":java-code"))

    // `FileDescriptorSupersetTest` builds descriptor sets from the `PersonProto`,
    // `ProjectProto` and `TaskProto` repository-local fixtures.
    testImplementation(project(":fixtures"))

    // Those fixtures carry gRPC-generated code, whose versions `tool-base`
    // supplies through the resolution strategy below rather than through
    // the coordinates themselves.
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
