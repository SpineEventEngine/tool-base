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

package io.spine.tools.util

import kotlin.reflect.KProperty0
import kotlin.text.isNotEmpty

/**
 * Verifies that the value of the property is not empty.
 *
 * If the property is empty an `IllegalArgumentException` is thrown with
 * the name of the exception.
 *
 * The primary usage scenario is to test properties passed to the primary constructor:
 * ```kotlin
 * init {
 *    ::myProperty.requireNonEmpty()
 * }
 * ```
 */
internal fun KProperty0<String>.requireNonEmpty() {
    require(get().isNotEmpty()) {
        "The property `${name}` cannot be empty."
    }
}
