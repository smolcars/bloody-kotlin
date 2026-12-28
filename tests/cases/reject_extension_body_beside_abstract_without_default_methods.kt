// REJECT: does not implement abstract member 'f'
// OPTIONS: -jvm-default=disable
// The type parameter of the unrelated interface's function has another name. kotlinc says that `C` must override it because it inherits
// multiple interface methods of it.
interface I1 { fun <T> T.f(): Int }
interface I2 : I1 { override fun <T> T.f() = 1 }
interface Other { fun <U> U.f(): Int }
class C : I1, I2, Other
