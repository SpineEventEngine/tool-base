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

package io.spine.tools.psi.java

import com.google.errorprone.annotations.CanIgnoreReturnValue
import com.intellij.psi.PsiModifier
import com.intellij.psi.PsiModifier.FINAL
import com.intellij.psi.PsiModifier.PRIVATE
import com.intellij.psi.PsiModifier.PUBLIC
import com.intellij.psi.PsiModifier.STATIC
import com.intellij.psi.PsiModifierList
import com.intellij.psi.PsiModifierListOwner
import org.jetbrains.annotations.NonNls

/**
 * Tells if this object has the modifier with the given [name].
 */
public fun PsiModifierListOwner.hasModifier(
    @PsiModifier.ModifierConstant @NonNls name: String): Boolean {
    return  modifierList?.hasModifierProperty(name) ?: false
}

/**
 * Returns `true` if the modifier [`final`][FINAL] is applied.
 */
public val PsiModifierListOwner.isFinal: Boolean
    get() = hasModifier(FINAL)

/**
 * Returns `true` if the modifier [`public`][PUBLIC] is applied.
 */
public val PsiModifierListOwner.isPublic: Boolean
    get() = hasModifier(PUBLIC)

/**
 * Returns `true` if the modifier [`private`][PRIVATE] is applied.
 */
public val PsiModifierListOwner.isPrivate: Boolean
    get() = hasModifier(PRIVATE)

/**
 * Returns `true` if the modifier [`static`][STATIC] is applied.
 */
public val PsiModifierListOwner.isStatic: Boolean
    get() = hasModifier(STATIC)


/**
 * Adds the [`public`][PUBLIC] modifier.
 */
@CanIgnoreReturnValue
public fun PsiModifierListOwner.makePublic(): PsiModifierListOwner {
    modifierList?.setIfAbsent(PUBLIC)
    return this
}

/**
 * Adds the [`final`][FINAL] modifier.
 */
@CanIgnoreReturnValue
public fun PsiModifierListOwner.makeFinal(): PsiModifierListOwner {
    modifierList?.setIfAbsent(FINAL)
    return this
}

/**
 * Adds the [`static`][STATIC] modifier.
 */
@CanIgnoreReturnValue
public fun PsiModifierListOwner.makeStatic(): PsiModifierListOwner {
    modifierList?.setIfAbsent(STATIC)
    return this
}

/**
 * Removes the [`public`][PUBLIC] modifier.
 */
@CanIgnoreReturnValue
public fun PsiModifierListOwner.removePublic(): PsiModifierListOwner {
    modifierList?.setModifierProperty(PUBLIC, false)
    return this
}

/**
 * Adds the given modifier to the list if it is not yet added.
 */
public fun PsiModifierList.setIfAbsent(
    @PsiModifier.ModifierConstant @NonNls modifier: String
) {
    if (!hasModifierProperty(modifier)) {
        setModifierProperty(modifier, true)
    }
}
