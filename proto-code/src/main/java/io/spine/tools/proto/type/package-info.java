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

/**
 * This package contains utilities for the Spine type system for the needs of the compile-time
 * checkers and processors.
 *
 * <p>DO NOT use these classes, as well as any other classes of the {@code plugin-base} module in
 * the production code.
 */

@CheckReturnValue
@NullMarked
package io.spine.tools.proto.type;

import com.google.errorprone.annotations.CheckReturnValue;
import io.spine.annotation.Internal;

import org.jspecify.annotations.NullMarked;
