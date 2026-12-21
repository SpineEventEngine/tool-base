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

package io.spine.tools.protobuf.gradle;

/**
 * Names of known Protobuf compiler plugins.
 */
public enum ProtocPluginName {

    /**
     * The standard Java protoc plugin.
     *
     * <p>Built into the Protobuf compiler.
     *
     * @see <a href="https://developers.google.com/protocol-buffers/docs/reference/java-generated">
     *         Java generated code reference</a>
     */
    java,

    /**
     * The standard Kotlin protoc plugin.
     *
     * <p>Built into the Protobuf compiler.
     *
     * @see <a href="https://developers.google.com/protocol-buffers/docs/reference/kotlin-generated">
     *         Kotlin generated code reference</a>
     */
    kotlin,

    /**
     * The standard JavaScript protoc plugin.
     *
     * <p>Built into the Protobuf compiler.
     *
     * @see <a href="https://developers.google.com/protocol-buffers/docs/reference/javascript-generated">
     *         Java generated code reference</a>
     */
    js,

    /**
     * The gRPC protoc plugin.
     *
     * <p>Generates service implementation bases and stubs for remote calls.
     *
     * @see <a href="https://grpc.io/docs/reference/java/generated-code/">gRPC generated code
     *         reference</a>
     */
    grpc,

    /**
     * The Spine code generation plugin.
     *
     * <p>Generates message interfaces as well as additional methods and nested classes for
     * messages.
     *
     * @see <a href="https://github.com/SpineEventEngine/base/tree/master/tools/protoc-plugin">the
     *         plugin feature overview</a>
     */
    spineProtoc,

    /**
     * The Dart code generation plugin.
     *
     * @see <a href="https://developers.google.com/protocol-buffers/docs/reference/dart-generated">
     *         Dart generated code reference</a>
     */
    dart
}
