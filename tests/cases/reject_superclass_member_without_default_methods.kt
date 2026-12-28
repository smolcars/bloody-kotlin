// REJECT: class 'OfSuperclass' is not abstract and does not implement abstract members: 'f', 'x'
// OPTIONS: -jvm-default=disable
// A body in an interface doesn't implement what a superclass leaves abstract, also if the class has to call the body itself.
interface I1 { val x: Int; fun f(): Int }
interface I2 : I1 { override val x: Int get() = 1; override fun f() = 2 }
abstract class Grand : I1 { abstract override val x: Int; abstract override fun f(): Int }
abstract class Base : Grand()
class OfSuperclass : Base(), I1, I2
