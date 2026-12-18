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

package io.spine.tools.psi.java;

import com.google.common.collect.ImmutableList;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiElementFactory;
import com.intellij.psi.PsiJavaCodeReferenceElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.tools.psi.java.PsiClassExtsKt.implement;
import static io.spine.tools.psi.java.PsiCommandsKt.execute;
import static io.spine.tools.psi.java.PsiClassExtsKt.doesImplement;
import static io.spine.tools.psi.java.PsiElementFactoryExtsKt.createClassReference;
import static io.spine.tools.psi.java.PsiModifierListOwnerExtsKt.removePublic;

@DisplayName("`PsiClass` extensions Java API should")
class PsiClassExtsJavaApiSpec {

    private static final PsiElementFactory elementFactory =
            Environment.INSTANCE.getElementFactory();

    private PsiClass cls;

    private final PsiJavaCodeReferenceElement runnable = createClassReference(
            elementFactory, Runnable.class.getCanonicalName(), ImmutableList.of(), null
    );

    @BeforeEach
    void createClass() {
        cls = elementFactory.createClass("Stub");
        // Remove the `public` modifier automatically added by the `ElementFactory`.
        // We need a "bare-bones" class in the tests.
        execute(() -> removePublic(cls));
    }

    @Test
    @DisplayName("provide alias for `implements` function")
    void methodAlias() {
        assertThat(doesImplement(cls, runnable)).isFalse();

        execute(() -> implement(cls, runnable));

        assertThat(doesImplement(cls, runnable)).isTrue();
    }
}
