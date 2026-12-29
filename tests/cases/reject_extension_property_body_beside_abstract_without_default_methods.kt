// REJECT: must override 'e' because it inherits multiple interface methods of it
// OPTIONS: -jvm-default=disable
// The type parameter of the unrelated interface's property has another name.
interface I1 { val <T> T.e: Int }
interface I2 : I1 { override val <T> T.e: Int get() = 1 }
interface Other { val <U> U.e: Int }
class C : I1, I2, Other
