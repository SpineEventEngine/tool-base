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

@file:Suppress("RemoveRedundantQualifierName")

import com.google.protobuf.gradle.id
import io.spine.dependency.lib.Grpc
import io.spine.dependency.lib.GrpcKotlin
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Base

/**
 * Protobuf fixtures for the tests of *this* repository — and nothing else.
 *
 * The types generated here exist to give the tests of other modules real
 * descriptors to work on: file layouts with and without `java_outer_classname`
 * or `java_package`, nested messages, and a service. They are consumed only as
 * `testImplementation(project(":fixtures"))`.
 *
 * This module is deliberately **not published**. The root `build.gradle.kts`
 * excludes it from `spinePublishing`, so no downstream project can depend on
 * these declarations, and they can be renamed or deleted whenever the tests
 * that use them change. Anything needed outside this repository belongs in
 * a published module instead.
 *
 * The Protobuf packages live under `spine.test.*` for the same reason: the
 * namespace marks them as fixtures and keeps them clear of the production
 * packages the other modules own.
 */
plugins {
    module
    protobuf
    id("io.spine.descriptor-set-file")
    id("io.spine.generated-sources")
}

description = "Protobuf fixtures for the tests of this repository. Not published."

configurations {
    all {
        resolutionStrategy {
            Grpc.forceArtifacts(project, this@all, this@resolutionStrategy)
        }
    }
}

dependencies {
    api(Base.lib)

    // `project.proto` declares a service, so the generated code — and every
    // test compiling against it — needs the gRPC runtime.
    listOf(
        Grpc.protobuf,
        Grpc.core,
        Grpc.stub,
        GrpcKotlin.stub,
    ).forEach {
        api(it)
    }
}

sourceSets {
    main {
        java.srcDirs("$projectDir/generated/main/grpc")
    }
}

protobuf {
    protoc {
        artifact = Protobuf.compiler
    }

    plugins {
        Grpc.ProtocPlugin.let {
            id(it.id) { artifact = it.artifact }
        }
        GrpcKotlin.ProtocPlugin.let {
            id(it.id) { artifact = it.artifact }
        }
    }

    generateProtoTasks.all().configureEach {
        builtins.maybeCreate("kotlin")
        plugins {
            id(Grpc.ProtocPlugin.id)
            id(GrpcKotlin.ProtocPlugin.id)
        }
    }
}

allowDuplicationInSourcesJar()
