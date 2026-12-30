// CASE: incompatible_with_a_superclass
// REJECT: incompatible
// REJECT: don't match
interface Base<T> { val x: Any get() = "B" }
open class S : Base<String>
interface J : Base<String> { override val x: String }
abstract class C : S(), J
interface B2 { val x: Any get() = "B"; fun g(): Any = 1 }
open class S2 : B2
interface J2 : B2 { override val x: String; override fun g(): String }
abstract class C2 : S2(), J2
open class S3 : B2 { override val x: Any get() = 1; override fun g(): Any = 2 }
abstract class C3 : S3(), J2
interface J4 : B2 { override val x: String get() = "s"; override fun g(): String = "2" }
abstract class C4 : S2(), J4
fun main() { }

// CASE: disabled_default_methods
// OPTIONS: -jvm-default=disable
interface Base<T> { val x: Any get() = "B" }
open class S : Base<String>
interface J : Base<String> { override val x: String }
abstract class C : S(), J
interface B2 { val x: Any get() = "B"; fun g(): Any = 1 }
open class S2 : B2
interface J2 : B2 { override val x: String; override fun g(): String }
abstract class C2 : S2(), J2
open class S3 : B2 { override val x: Any get() = 1; override fun g(): Any = 2 }
interface J4 : B2 { override val x: String get() = "s"; override fun g(): String = "2" }
abstract class C4 : S2(), J4
fun main() { println(C4::class) }

// CASE: extension_property
interface W { val Int.p: Any get() = 1 }
interface N : W { override val Int.p: String get() = "n" }
class C : W, N
fun a(c: C) { with(c) { println(1.p.length) } }
fun main() { a(C()) }

// CASE: members
interface W { fun k(x: Int): Any = 1 ; val q: Any get() = 1; fun Int.e(): Any = 1 }
interface N : W { override fun k(x: Int) = "n"; override val q get() = "n"; override fun Int.e() = "e" }
class C : W, N
fun a(c: C) { println(c.k(1).length) }
fun b(c: C) { println(c.q.length) }
fun d(c: C) { println(with(c) { 1.e().length }) }
fun main() { a(C()); b(C()); d(C()) }
