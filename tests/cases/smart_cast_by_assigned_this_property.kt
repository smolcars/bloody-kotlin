// A val that an initializer assigns as this.x has the value's type after it, as x = v gives it.
class Manager
class Cleaner(val m: Manager) { companion object { fun get(m: Manager) = Cleaner(m) } }
class Pin(val c: Cleaner?) { fun with(c: Cleaner) = Pin(c) }
class Client(given: Manager?, plain: Boolean) {
    private val m: Manager?
    val c: Cleaner?
    val p: Pin
    init {
        if (plain) { this.m = null; this.c = null; this.p = Pin(null) }
        else if (given != null) { this.m = given!!; this.c = Cleaner(given)!!; this.p = Pin(null).with(c) }
        else { this.m = Manager(); this.c = Cleaner.get(m); this.p = Pin(null).with(this.c) }
    }
}
class All(given: Any?) {
    val a: String?; val b: Any; val n: Int?; val l: List<Int>?
    init {
        this.a = "text"; println(a.length + this.a.length)
        this.b = given as String; println(b.length)
        this@All.n = 5; println(n + 1)
        if (given is String) this.l = listOf(1) else this.l = listOf(2, 3)
        println(l.size); val f = { l.size }; println(f())
    }
}
fun main() {
    println(Client(null, false).p.c != null); println(Client(Manager(), false).p.c != null); println(Client(null, true).p.c)
    All("abc")
}
