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

package io.spine.tools.code;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.spine.testing.Assertions.assertIllegalArgument;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("`Indent` should")
class IndentTest {

    @Test
    @DisplayName("prohibit negative values")
    void prohibitNegativeValue() {
        assertIllegalArgument(() -> Indent.of(-1));
    }

    @Test
    @DisplayName("allow zero indent")
    void allowZeroIndent() {
        var zeroIndent = Indent.of(0);
        assertEquals(0, zeroIndent.size());
        assertTrue(zeroIndent.toString()
                             .isEmpty());
    }

    @Test
    @DisplayName("allow custom size")
    void allowCustomSize() {
        var ofThree = Indent.of(3);
        assertEquals(3, ofThree.size());
        assertEquals("   ", ofThree.toString());
    }

    @Test
    @DisplayName("provide convenient methods")
    void returnPopularConstants() {
        assertEquals(2, Indent.of2()
                              .size());
        assertEquals(4, Indent.of4()
                              .size());
    }

    @Test
    @DisplayName("return constant for popular values")
    void returnConstantsByPopularValues() {
        assertSame(Indent.of2(), Indent.of(2));
        assertSame(Indent.of4(), Indent.of(4));
    }
}
