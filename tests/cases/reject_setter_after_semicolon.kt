// REJECT: Expecting member declaration
class A {
    var s = "a";
    private set
}
fun main() { println(A().s) }
