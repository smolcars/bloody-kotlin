// REJECT: must override 'f' because it inherits multiple interface methods of it
// OPTIONS: -jvm-default=disable
// Nor does the body of one interface implement what an unrelated one leaves abstract, for a function either.
interface I1 { fun f(): Int }
interface I2 : I1 { override fun f() = 1 }
interface Other { fun f(): Int }
class C : I2, Other
