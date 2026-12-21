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

package io.spine.tools.gradle.lib

import com.google.protobuf.Message

/**
 * The base interface for extensions that can be converted to a Protobuf message.
 *
 * @param P The type of the message to which the extension converts.
 */
public interface ConvertableExtension<P : Message> {

    /**
     * Extracts the data set in the extension into a Protobuf message.
     */
    public fun toProto(): P
}
