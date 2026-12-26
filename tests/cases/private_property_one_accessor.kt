// kotlinc makes no method for a private property's accessor that isn't written,
// also if the other one is. A function can have its name.
// LIBRARY: true
// FILE: lib/Lib.kt
package lib

open class Base {
    private var site: String = "b"
        set(value) { field = "$value!" }
    private var n: Int = 1
        get() = field + 1
    fun getSite(): String { site += "x"; return site }
    fun setN(v: Int) { n = v }
    fun n() = n
}
// FILE: Main.kt
import kotlin.reflect.KMutableProperty0
import lib.Base

interface Listener { fun getSite(): String? }

@JvmInline value class Id(val n: Int)

class Model : Listener {
    private var site: String? = null
        set(value) { field = value; log += "set $value;" }
    private var log = ""
    override fun getSite(): String? = site

    private var count: Int = 1
        get() = field * 10
    fun setCount(n: Int) { count = n + 1 }

    private var id: Id = Id(3)
        set(value) { field = Id(value.n + 1) }
    private var ids: List<Int> = listOf(1)
        set(value) { field = value + 0 }

    inner class Inner { fun touch() { site += "i"; count += 2; id = Id(id.n); ids += 7 } }

    fun go(): String {
        site = "a"
        val read = { site }
        val o = object { fun f(): String { site = site + "o"; count++; return "$site $count ${id.n} $ids" } }
        Inner().touch()
        val r: KMutableProperty0<String?> = ::site
        r.set(r.get() + "r")
        val c: KMutableProperty0<Int> = ::count
        c.set(4)
        setCount(5)
        return "${read()} ${o.f()} ${getSite()} ${c.get()} $log ${id.n} $ids"
    }
}

private var top: String = "t"
    set(value) { field = "$value!" }
fun getTop(): String = top
private var low: Int = 1
    get() = field + 1
fun setLow(n: Int) { low = n }

object Single {
    private var top: String = "t"
        set(value) { field = "$value!" }
    fun getTop(): String { top += "s"; return object { fun f() = top }.f() }
}

class Host {
    companion object {
        private var own: String = "c"
            set(value) { field = "$value?" }
        private var mark: Int = 0
            get() = field + 100
        fun getOwn(): String { own += "z"; return { own }() }
        fun setMark(n: Int) { mark = n }
        private val o = object { fun f() { own += "w"; mark += 1 } }
        inline fun twice(f: () -> Unit) { f(); f() }
    }
    fun more(): String { setMark(5); o.f(); twice { own += "t" }; return getOwn() + mark }
}

class Later { fun f(): String { low = 6; val r = ::top; return r.get() + top + low } }

class Sub : Base() {
    private var site: Int = 1
        set(value) { field = value }
    fun f(): Int { site += 1; return site }
}

fun methods(c: Class<*>) = c.declaredMethods.map { it.name }.filter { '$' !in it }.sorted()

fun main() {
    println(Model().go())
    top = "u"
    println(getTop())
    setLow(4)
    println(low)
    println(Single.getTop())
    println(Host().more())
    println(Later().f())
    val s = Sub()
    s.setN(4)
    println(s.getSite() + s.n() + s.f())
    for (c in listOf(Model::class.java, Single::class.java, Host::class.java, Host.Companion::class.java, Class.forName("MainKt"))) {
        println(methods(c))
    }
}
