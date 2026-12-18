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

import com.google.common.collect.ImmutableSet;
import io.spine.tools.gradle.GradlePlugin;
import io.spine.tools.gradle.PluginScript;
import io.spine.tools.gradle.project.PluginTarget;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

import java.util.Set;
import java.util.function.Consumer;

import static com.google.common.collect.Sets.newHashSet;

/**
 * A test implementation of {@link PluginTarget}.
 *
 * <p>Memoizes the applied plugins.
 */
public final class MemoizingPluginRegistry implements PluginTarget {

    private final Set<GradlePlugin<?>> plugins = newHashSet();
    private final Set<PluginScript> pluginScripts = newHashSet();

    @Override
    public void apply(GradlePlugin<?> plugin) {
        plugins.add(plugin);
    }

    @Override
    public void apply(PluginScript pluginScript) {
        pluginScripts.add(pluginScript);
    }

    @Override
    public boolean isApplied(GradlePlugin<?> plugin) {
        return plugins.contains(plugin);
    }

    public ImmutableSet<GradlePlugin<?>> plugins() {
        return ImmutableSet.copyOf(plugins);
    }

    public ImmutableSet<PluginScript> pluginScripts() {
        return ImmutableSet.copyOf(pluginScripts);
    }

    @Override
    public <P extends Plugin<Project>> void with(GradlePlugin<P> plugin, Consumer<P> action) {
        // Do nothing.
    }
}
