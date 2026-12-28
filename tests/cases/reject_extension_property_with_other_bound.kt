// REJECT: does not implement
// OPTIONS: -jvm-default=disable
// The type parameters of the two properties have different bounds.
interface B { val <T : CharSequence> T.n: Int }
interface A { val <T : Number> T.n: Int get() = 1 }
class C : B, A
