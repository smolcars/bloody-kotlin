// NAMES:
// ONLY OURS: Main.kt:6:15: warning: MISSING_DEPENDENCY_SUPERCLASS_WARNING
// FILE: hidden/Base.java
package dep;

public class Base {}
// FILE: hidden/Callback.java
package dep;

public interface Callback { default void foo() {} }
// FILE: lib/Test.java
package lib;

public class Test extends dep.Base {
    public static void take(ThemeCallback c) {}
    public void own() {}
    public static Test make() { return new Test(); }
}
// FILE: lib/ThemeCallback.java
package lib;

public interface ThemeCallback extends dep.Callback { void callback(boolean isDark); }
// FILE: Main.kt
package a

import lib.*

fun f(t2: ThemeCallback) {
    Test.take {}
    t2.callback(true)
    Test.make().own()
    Test().own()
}
class Sub : ThemeCallback {
    override fun callback(isDark: Boolean) {}
}
