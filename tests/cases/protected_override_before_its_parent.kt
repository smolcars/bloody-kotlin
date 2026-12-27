// An override without a modifier is protected too where its class comes before its superclasses.
open class Child : Parent() { override val q = N(3); override val Int.e: N get() = N(this) ; fun show() { println(q.n + 5.e.n) } }
open class Parent : Grand() { override val q = N(2); override val Int.e: N get() = N(this + 1) }
open class Grand { protected class N(val n: Int); protected open val q = N(1); protected open val Int.e: N get() = N(0) }

fun main() {
    Child().show()
    println(Child::class.java.declaredMethods.filter { it.name.startsWith("get") }.map { it.name + java.lang.reflect.Modifier.toString(it.modifiers) }.sorted())
}
