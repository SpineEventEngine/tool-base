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

package io.spine.tools.fs;

import com.google.common.testing.EqualsTester;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.spine.testing.Assertions.assertIllegalArgument;
import static io.spine.testing.Assertions.assertIllegalState;
import static java.util.Collections.emptySet;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("`ExternalModule` should")
class ExternalModuleTest {

    private static final String moduleName = "module";

    @Test
    @DisplayName("not have an empty name")
    void notHaveEmptyModuleName() {
        assertIllegalArgument(() -> newModule("", "some/directory"));
    }

    @Test
    @DisplayName("be equal if module name and patterns are same")
    void equals() {
        new EqualsTester()
                .addEqualityGroup(ExternalModule.spineWeb(), ExternalModule.spineWeb())
                .addEqualityGroup(new ExternalModule("a-module", emptySet()))
                .addEqualityGroup(new ExternalModule("b-module", emptySet()))
                .testEquals();
    }

    @Test
    @DisplayName("resolve an import if the directory is same as in the pattern")
    void resolveIfDirectorySame() {
        var module = newModule(moduleName, "d");
        var origin = FileReference.of("./../../d/f.js");
        var result = module.fileInModule(origin);
        var expected = FileReference.of(moduleName + "/d/f.js");
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("resolve an import for a subdirectory of a pattern")
    void resolveForSubdirectoryPattern() {
        var module = newModule(moduleName, "d/*");
        var origin = FileReference.of("./../../d/d2/f.js");
        var result = module.fileInModule(origin);
        var expected = FileReference.of(moduleName + "/d/d2/f.js");
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("resolve an import if subdirectories match but root is absent")
    void resolveImportMatchingSubdirectories() {
        var module = newModule(moduleName, "d/d2/d3");
        var origin = FileReference.of("./../../d2/d3/f.js");
        var result = module.fileInModule(origin);
        var expected = FileReference.of(moduleName + "/d/d2/d3/f.js");
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("resolve an import if subdirectories match by pattern but root is absent")
    void resolveImportMatchingAnySubdirectories() {
        var module = newModule(moduleName, "d/d2/d3/*");
        var origin = FileReference.of("./../../d2/d3/d4/f.js");
        var result = module.fileInModule(origin);
        var expected = FileReference.of(moduleName + "/d/d2/d3/d4/f.js");
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("compose an import path only if package is provided by the module")
    void acceptOnlyProvidedProto() {
        var module = newModule(moduleName, "should_not_match_it");
        var reference = FileReference.of("d/index_pb.js");
        assertIllegalState(() -> module.fileInModule(reference));
    }

    private static ExternalModule newModule(String moduleName, String directoryPattern) {
        var pattern = DirectoryPattern.of(directoryPattern);
        var patterns = singletonList(pattern);
        return new ExternalModule(moduleName, patterns);
    }
}
