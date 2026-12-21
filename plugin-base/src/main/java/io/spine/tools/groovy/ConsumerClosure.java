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

package io.spine.tools.groovy;

import groovy.lang.Closure;
import io.spine.annotation.Internal;

import java.io.Serial;
import java.io.Serializable;
import java.util.function.Consumer;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * An implementation of Groovy {@code Closure} which calls a given {@link Consumer} function with
 * a passed parameter and returns no value.
 *
 * <p>It it required that the {@link Consumer} function is serializable. See {@link Action} for
 * a serializable consumer.
 *
 * @param <T> the type of the closure parameter
 */
public final class ConsumerClosure<T> extends Closure<Void> {

    @Serial
    private static final long serialVersionUID = 0L;

    private final Action<? super T> action;

    private ConsumerClosure(Action<? super T> action) {
        super(ConsumerClosure.class);
        this.action = action;
    }

    /**
     * Creates a new closure with the given action.
     *
     * @param action the action to execute upon the closure argument
     * @param <T> the type of the closure argument
     * @return new closure
     */
    public static <T> ConsumerClosure<T> closure(Action<? super T> action) {
        checkNotNull(action);
        return new ConsumerClosure<>(action);
    }

    @SuppressWarnings("unused")
        // This is the method called when the closure is invoked.
        // Accessed via Groovy reflection.
    private void doCall(T thisInstance) {
        action.accept(thisInstance);
    }

    /**
     * An action to execute upon the closure argument.
     *
     * <p>This type is a {@link FunctionalInterface} which extends the standard {@link Consumer}
     * interface and is {@link Serializable}.
     *
     * @param <T> the type of the argument
     */
    @FunctionalInterface
    public interface Action<T> extends Consumer<T>, Serializable {}
}
