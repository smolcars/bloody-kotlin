// CASE: of a Kotlin interface
// NAMES:
// FILE: hidden/dep.kt
package dep

interface Callback { fun foo() {} }
// FILE: lib/lib.kt
package lib

import dep.Callback

fun interface ThemeCallback : Callback { fun callback(isDark: Boolean) }
fun takeTheme(c: ThemeCallback) {}
// FILE: Main.kt
import lib.*

val themeCallback = ThemeCallback {}
val themeCallbackConversion: ThemeCallback = {}
val f: (Boolean) -> Unit = {}
val conv2: ThemeCallback = ThemeCallback(f)
fun box(): String {
    takeTheme {}
    takeTheme(f)
    takeTheme(::g)
    return "OK"
}
fun g(b: Boolean) {}
// CASE: of a Java interface
// NAMES:
// FILE: hidden/Callback.java
package dep;

public interface Callback { void foo(); }
// FILE: lib/JThemeCallback.java
package lib;

public interface JThemeCallback extends dep.Callback { void callback(boolean isDark); }
// FILE: lib/Test.java
package lib;

public class Test { public static void take(JThemeCallback c) {} }
// FILE: Main.kt
import lib.*

class FrontendThemeManager {
    val nativeThemeCallback = JThemeCallback {}
    val nativeThemeCallbackConversion: JThemeCallback = {}
}
fun box(): String {
    Test.take {}
    return "OK"
}
