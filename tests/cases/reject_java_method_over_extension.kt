// REJECT: accidental override
// A Java method has the JVM signature of an extension, but isn't one, so a function can't override both.
// FILE: J.java
public class J extends K {
    @Override public String foo(String s) { return "java" + s; }
}
// FILE: Main.kt
open class K {
    open fun String.foo(): String = "extension $this"
}

class Sub : J() {
    override fun foo(s: String): String = "sub $s"
}

fun main() {
    println(Sub().foo("a"))
}
