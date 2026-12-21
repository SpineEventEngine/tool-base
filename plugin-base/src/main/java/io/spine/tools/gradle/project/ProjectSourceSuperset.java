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

import io.spine.tools.gradle.GeneratedSourceRoot;
import org.gradle.api.Project;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.tools.gradle.project.Projects.getSourceSets;

/**
 * A {@link SourceSuperset} implementation based on source sets of a Gradle project.
 *
 * <p>{@code ProjectSourceSuperset} does not try to resolve any files or find the current project
 * source sets unless {@link #register} is called.
 */
public final class ProjectSourceSuperset implements SourceSuperset {

    private final Project project;

    private ProjectSourceSuperset(Project project) {
        this.project = project;
    }

    /**
     * Creates a new instance for the given project.
     */
    public static ProjectSourceSuperset of(Project project) {
        checkNotNull(project);
        return new ProjectSourceSuperset(project);
    }

    @Override
    public void register(GeneratedSourceRoot rootDirectory) {
        checkNotNull(rootDirectory);
        var sourceSets = getSourceSets(project);
        sourceSets.forEach(sourceSet -> {
            var scopeDir = rootDirectory.sourceSet(sourceSet.getName());
            sourceSet.getJava()
                     .srcDirs(scopeDir.java(), scopeDir.spine(), scopeDir.grpc());
            sourceSet.getResources()
                     .srcDir(scopeDir.resources());
        });
    }
}
