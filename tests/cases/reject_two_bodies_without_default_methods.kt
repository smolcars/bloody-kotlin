// REJECT: must override 'x' because it inherits multiple interface methods of it
// OPTIONS: -jvm-default=disable
// The method that a class gets to call an interface's body isn't its own: the body of an unrelated interface still counts.
interface I1 { val x: Int }
interface I2 : I1 { override val x: Int get() = 1 }
interface Other { val x: Int get() = 2 }
class C : I1, I2, Other
