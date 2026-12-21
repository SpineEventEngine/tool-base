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

import io.spine.io.Resource;
import io.spine.tools.gradle.GradlePlugin;
import io.spine.tools.gradle.PluginScript;
import org.gradle.api.plugins.JavaPlugin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

@DisplayName("`MemoizingPluginRegistry` should")
class MemoizingPluginRegistryTest {

    @Test
    @DisplayName("memoize the given plugin")
    void memoizePlugin() {
        GradlePlugin<?> plugin = GradlePlugin.implementedIn(JavaPlugin.class);
        var registry = new MemoizingPluginRegistry();
        registry.apply(plugin);
        assertThat(registry.isApplied(plugin)).isTrue();
        assertThat(registry.plugins()).containsExactly(plugin);
        assertThat(registry.pluginScripts()).isEmpty();
    }

    @Test
    @DisplayName("memoize the given plugin script")
    void memoizePluginScript() {
        var resource = Resource.file("build.gradle", getClass().getClassLoader());
        var script = PluginScript.declaredIn(resource);
        var registry = new MemoizingPluginRegistry();
        registry.apply(script);
        assertThat(registry.pluginScripts()).containsExactly(script);
        assertThat(registry.plugins()).isEmpty();
    }
}
