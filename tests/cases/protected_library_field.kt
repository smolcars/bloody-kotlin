class Impl : l.Db() { override fun go() { val d = object : l.Db.Del() { override fun open() { val c: List<String>? = mCb; mD = "x"; println(c); println(mD) } }; d.open() } }
fun main() = Impl().go()
// FILE: lib/Lib.kt
package l
abstract class Db { @Suppress("X") @Deprecated("Will be hidden") @JvmField protected var mCb: List<String>? = listOf("a"); @Volatile @JvmField @Deprecated("w") protected var mD: String? = null; abstract fun go(); abstract class Del { abstract fun open() } }
