// REJECT: does not implement
// A superclass's private member doesn't implement an interface's.
interface A { fun f(): Int }
interface B { fun String.f(): Int }
interface C { val String.f: Int }
open class PA { private fun f() = 7 }
open class PB { private fun String.f() = 7 }
open class PC { private val String.f get() = 7 }
class CA : PA(), A
class CB : PB(), B
class CC : PC(), C
