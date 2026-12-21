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

package io.spine.tools.gradle;

import com.google.common.testing.EqualsTester;
import com.google.common.testing.NullPointerTester;
import org.gradle.api.plugins.JavaLibraryPlugin;
import org.gradle.api.plugins.JavaPlugin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.testing.NullPointerTester.Visibility.PACKAGE;
import static io.spine.tools.gradle.GradlePlugin.implementedIn;

@DisplayName("GradlePlugin should")
class GradlePluginTest {

    @Test
    @DisplayName("not accept nulls")
    void notAcceptNulls() {
        new NullPointerTester()
                .testStaticMethods(GradlePlugin.class, PACKAGE);
    }

    @Test
    @DisplayName("define equals() and hashCode()")
    void equality() {
        new EqualsTester()
                .addEqualityGroup(implementedIn(JavaPlugin.class),
                                  implementedIn(JavaPlugin.class))
                .addEqualityGroup(implementedIn(JavaLibraryPlugin.class))
                .testEquals();
    }
}
