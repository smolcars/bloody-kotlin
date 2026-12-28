// CASE: missing
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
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
// CASE: messages
// REJECT: cannot access 'dep.Base' which is a supertype of 'lib.Test'
// REJECT: cannot access 'dep.Callback' which is a supertype of 'lib.ThemeCallback'
// REJECT: cannot access 'dep.Callback' which is a supertype of 'a.Sub'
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
// CASE: there
// NAMES:
// FILE: lib/Base.java
package dep;

public class Base {}
// FILE: lib/Callback.java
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
