// REJECT: type mismatch: inferred type is
class A
class Box(val v: A?)
fun f(b: Box?): Any? { if (b?.v == null) { var x = b?.v; x = A(); return x }; return 0 }
