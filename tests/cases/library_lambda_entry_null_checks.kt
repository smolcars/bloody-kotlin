// Lambdas of a library's inline functions that get null for a parameter that isn't nullable: those that stay objects throw, those that kotlinc inlines don't.
// FILE: J.java
import java.util.*; public class J { public static <T> List<T> nullList() { return Collections.singletonList(null); } }
// CASE: objects and arguments
// FILE: lib/Lib.kt
package lib
inline fun text(x: String, f: (String) -> Any? = { "body:$it" }): Any? = f(x)
inline fun crossed(x: String, crossinline f: (String) -> Any? = { "body:$it" }): () -> Any? = { f(x) }
inline fun kept(x: String, noinline f: (String) -> Any? = { "body:$it" }): Any? = f(x)
inline fun nested(f: () -> (String) -> Any? = { { s -> "body:$s" } }): (String) -> Any? = f()
fun ordinary(x: String, f: (String) -> Any? = { "body:$it" }): Any? = f(x)
inline fun returned(): (String) -> Any? = { "body:$it" }
var kept: Any? = null
fun nullText(): String = (listOf(null) as List<String>)[0]
inline var top: (String) -> Any?
    get() = { "got:$it" }
    set(f) { kept = f(nullText()) }
var stored: (String) -> Any?
    get() = { "got:$it" }
    set(f) { kept = f(nullText()) }
context(c: C)
inline var contextual: (String) -> Any?
    get() = { "got:$it" }
    set(f) { kept = f(nullText()) }
context(c: C)
var storedInContext: (String) -> Any?
    get() = { "got:$it" }
    set(f) { kept = f(nullText()) }
class Box<T>
inline var <T> Box<T>.boxed: T
    get() = null!!
    set(f) { kept = (f as (Any?) -> Any?)(null) }
class C {
    inline var member: (String) -> Any?
        get() = { "got:$it" }
        set(f) { kept = f(nullText()) }
}
// FILE: Main.kt
import lib.*
fun nullStr(): String { val l: List<String> = J.nullList(); return l[0] }
fun t(name: String, block: () -> Any?) {
    println(name + " " + try { "OK:${block()}" } catch (e: Throwable) { e.javaClass.simpleName + (e.message ?: "").substringAfter(", parameter ", "") })
}
fun main() {
    t("text explicit") { text(nullStr()) { "b:$it" } }
    t("crossed explicit") { crossed(nullStr()) { "b:$it" }() }
    t("kept") { kept(nullStr()) }
    t("kept explicit") { kept(nullStr()) { "b:$it" } }
    t("nested") { nested()(nullStr()) }
    t("ordinary") { ordinary(nullStr()) }
    t("returned") { returned()(nullStr()) }
    t("setter") { top = { "b:$it" }; kept }
    t("qualified setter") { lib.top = { "b:$it" }; kept }
    t("setter that isn't inline") { stored = { "b:$it" }; kept }
    t("contextual setter") { with(C()) { contextual = { "b:$it" } }; kept }
    t("contextual setter that isn't inline") { with(C()) { storedInContext = { "b:$it" } }; kept }
    t("setter of a type parameter") { Box<(String) -> Any?>().boxed = { "b:$it" }; kept }
    t("member setter") { C().member = { "b:$it" }; kept }
}

// CASE: setters in companion blocks
// LIBRARY OPTIONS: -Xcompanion-blocks-and-extensions
// OPTIONS: -Xcompanion-blocks-and-extensions
// FILE: lib/Lib.kt
package lib
fun nullText(): String = (listOf(null) as List<String>)[0]
class A {
    companion {
        inline var inBlock: (String) -> Any?
            get() = { it }
            set(f) { println(f(nullText())) }
        var stored: (String) -> Any?
            get() = { it }
            set(f) { println(f(nullText())) }
    }
}
companion inline var A.extension: (String) -> Any?
    get() = { it }
    set(f) { println(f(nullText())) }
// FILE: Main.kt
import lib.*
class B {
    companion {
        inline var inBlock: (String) -> Any?
            get() = { it }
            set(f) { println(f(nullText())) }
        fun assign() { inBlock = { "unqualified" } }
    }
}
companion inline var B.extension: (String) -> Any?
    get() = { it }
    set(f) { println(f(nullText())) }
fun main() {
    A.inBlock = { "block" }
    A.extension = { "extension" }
    B.inBlock = { "own block" }
    B.assign()
    B.extension = { "own extension" }
    try { A.stored = { "stored" } } catch (e: NullPointerException) { println("NPE") }
}

// CASE: omitted arguments
// KNOWN BUG: jetbrains then ours: NullPointerException: Parameter specified as non-null is null
// FILE: lib/Lib.kt
package lib
inline fun text(x: String, f: (String) -> Any? = { "body:$it" }): Any? = f(x)
inline fun crossed(x: String, crossinline f: (String) -> Any? = { "body:$it" }): () -> Any? = { f(x) }
// FILE: Main.kt
import lib.*
fun main() {
    val l: List<String> = J.nullList()
    println(text(l[0]))
    println(crossed(l[0])())
}
