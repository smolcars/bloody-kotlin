// REJECT: does not implement
// OPTIONS: -jvm-default=disable
// An extension property without a context parameter doesn't implement one that has it.
interface B { context(s: String) val Int.n: Int }
interface A { val Int.n: Int get() = 1 }
class C : B, A
