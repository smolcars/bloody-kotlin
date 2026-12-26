import q.*

// A file class named like an object inside it leaves the object's metadata alone.
fun main() {
    println(Same.made.n + Same.TAG)
    println(Same::class.java.annotations.count { it.annotationClass.simpleName == "Metadata" })
    println(Same::class.java.getAnnotation(Metadata::class.java).kind)
}
// FILE: Same.kt
@file:JvmName("Same")
package q
class R(val n: Int = 3)
/** The file's class name is the object's own. */
object Same {
    const val TAG = 2
    @JvmStatic val made by lazy { R() }
}
