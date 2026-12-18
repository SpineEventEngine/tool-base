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

package io.spine.tools.gradle.task;

/**
 * This enum mimics Gradle tasks defined by the Spine Model Compiler for Java
 * for the purposes of {@link GradleTaskBuilderSpec}.
 */
enum GivenTaskName implements TaskName {

    /**
     * Additional cleanup task added to the Gradle lifecycle.
     */
    preClean,

    /**
     * Generates source code of rejections in the {@code main} scope.
     */
    generateRejections,

    /**
     * Generates source code of rejections in the {@code test} scope.
     */
    generateTestRejections,

    /**
     * Generates the helper types for declaring columns in the {@code main} scope.
     */
    generateColumnInterfaces,

    /**
     * Generates the helper types for declaring columns in the {@code test} scope.
     */
    generateTestColumnInterfaces,

    /**
     * Annotates the Java sources generated from {@code .proto} files the {@code main} scope.
     */
    annotateProto,

    /**
     * Annotates the Java sources generated from {@code .proto} files the {@code test} scope.
     */
    annotateTestProto,

    /**
     * Merges all the known type descriptors of the module into one in the {@code main} scope.
     */
    mergeDescriptorSet,

    /**
     * Merges all the known type descriptors of the module into one in the {@code test} scope.
     */
    mergeTestDescriptorSet,

    /**
     * Creates the Protobuf compiler plugin configuration.
     *
     * <p>Works only with the {@code main} scope.
     */
    writePluginConfiguration,

    /**
     * Creates the Protobuf compiler plugin test configuration.
     */
    writeTestPluginConfiguration,

    /**
     * Creates the {@code desc.ref} file containing the reference to the descriptor file(s) with
     * the known types.
     *
     * <p>Works only with the {@code main} scope descriptors.
     */
    writeDescriptorReference,

    /**
     * Creates the {@code desc.ref} file containing the reference to the descriptor file(s) with
     * the known types.
     *
     * <p>Works only with the {@code test} scope descriptors.
     */
    writeTestDescriptorReference,

    /**
     * Verifies correctness of the domain model definition.
     */
    verifyModel
}
