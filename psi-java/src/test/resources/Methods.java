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

import java.util.function.Predicate;

/**
 * This is a stub Java class for testing extensions of {@code PsiMethod}.
 *
 * @see io.spine.tools.psi.java.PsiMethodExtsSpec
 */
class Methods extends Runnable, Predicate<String> {

    /**
     * The method which is not annotated with {@code Override} because this method
     * does not really override.
     */
    public fun notOverriding() {
        // Do nothing.
    }

    /**
     * The method which is rightfully annotated with {@code Override}.
     */
    @Override
    public void run() {
        // Do nothing.
    }

    /**
     * The method which should be annotated with with {@code Override}, but is not.
     */
    public boolean test(String s) {
        return s.isEmpty();
    }

    /**
     * A static method.
     */
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
