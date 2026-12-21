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

package io.spine.tools.gradle.project;

import io.spine.logging.WithLogging;
import io.spine.tools.gradle.GradlePlugin;
import io.spine.tools.gradle.PluginScript;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

import java.util.function.Consumer;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.lang.String.format;

/**
 * An implementation of {@link PluginTarget} based on a Gradle {@link Project}.
 */
public final class PlugableProject implements PluginTarget, WithLogging {

    private final Project project;

    public PlugableProject(Project project) {
        this.project = checkNotNull(project);
    }

    @Override
    public <P extends Plugin<Project>> void with(GradlePlugin<P> pluginType, Consumer<P> action) {
        checkNotNull(pluginType);
        checkNotNull(action);

        if (isApplied(pluginType)) {
            accept(pluginType, action);
        } else {
            project.getPlugins()
                   .withType(pluginType.implementationClass(),
                             project -> accept(pluginType, action));
        }
    }

    private <P extends Plugin<Project>> void accept(GradlePlugin<P> pluginType, Consumer<P> action) {
        var plugin = project.getPlugins()
                            .getAt(pluginType.implementationClass());
        action.accept(plugin);
    }

    @Override
    public void apply(GradlePlugin<?> plugin) {
        checkNotNull(plugin);

        if (isNotApplied(plugin)) {
            var pluginManager = project.getPluginManager();
            pluginManager.apply(plugin.implementationClass());
        } else {
            logger().atDebug().log(() -> format(
                "Plugin `%s` is already applied.", plugin.className()
            ));
        }
    }

    @Override
    public void apply(PluginScript pluginScript) {
        pluginScript.apply(project);
    }

    @Override
    public boolean isApplied(GradlePlugin<?> plugin) {
        checkNotNull(plugin);
        var plugins = project.getPlugins();
        var result = plugins.hasPlugin(plugin.implementationClass());
        return result;
    }
}
