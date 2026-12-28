// REJECT: 1:64: smart cast to 'String' is impossible, because 'p' is a property that can change
class C { var p: String? = "a"; fun f() { if (p != null) error(p) } }
fun main() {}
