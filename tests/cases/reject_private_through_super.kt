// REJECT: cannot access 'id': it is private in 'A'
open class A { private var id = 1 }
class B : A() { fun go() { super.id = 4 } }
fun main() { B().go() }
