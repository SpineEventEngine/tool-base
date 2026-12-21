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

package given.java.source;

/**
 * This source code is used Java source code parsing tests.
 */
public class ClassWithNested {

    public static class InnerOne {

        private class NonStaticInner {
            private int value;
        }
    }

    private class InterimInner {
        private String value;
    }

    public static class InnerTwo {

        public static enum MyEnum {
            ONE, TWO, THREE
        }

        @Subscribe
        public static @Nullable MyEnum pickOne(int seed) {
            return MyEnum.ONE;
        }
    }
}
