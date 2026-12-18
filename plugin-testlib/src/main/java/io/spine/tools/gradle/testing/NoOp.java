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

package io.spine.tools.gradle.testing;

import org.gradle.api.Action;

/**
 * An empty project action.
 */
public enum NoOp implements Action<Object> {

    ACTION;

    @Override
    public void execute(Object ignored) {
        // NoOp
    }

    @SuppressWarnings("unchecked") // No matter, as the action is NoOp.
    public static <T> Action<T> action() {
        return ((Action<T>) ACTION);
    }
}
