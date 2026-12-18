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

import io.spine.io.Resource;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A Gradle project plugin implemented in a {@code .gradle} script.
 *
 * <p>The script file lays in the Bootstrap plugin classpath. The Bootstrap plugin may
 * {@link #apply} this plugin to a project.
 */
public final class PluginScript implements Plugin<Project> {

    private final Resource resourceFile;

    private PluginScript(Resource resourceFile) {
        this.resourceFile = resourceFile;
    }

    public static PluginScript declaredIn(Resource resourceFile) {
        checkNotNull(resourceFile);
        return new PluginScript(resourceFile);
    }

    @Override
    public void apply(Project target) {
        target.apply(config -> config.from(resourceFile.locate()));
    }
}
