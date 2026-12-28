// PLUGIN: serialization
// LIBRARY PLUGIN:
// UNSUPPORTED: the superclass N was compiled without the serialization plugin, nor does kotlinc compile its subclass
// FILE: lib/N.kt
package np

@kotlinx.serialization.Serializable
open class N(val n: Int = 1)
// FILE: Main.kt
@kotlinx.serialization.Serializable
class A(val a: Int = 2) : np.N()
