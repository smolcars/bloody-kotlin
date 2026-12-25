class Impl : r.Rd() { override fun go() { val d = object : r.Rd.Del() { override fun open() { val c: List<String>? = mCb; mD = "x"; println(c); println(mD) } }; d.open() } }
fun main() = Impl().go()
// FILE: r/Rd.java
package r; public abstract class Rd { @Deprecated protected java.util.List<String> mCb; @Deprecated protected volatile String mD; public abstract void go(); public static abstract class Del { public abstract void open(); } }
