// REJECT: 'hashCode' hides member of supertype
class A {
    companion object
    override fun hashCode() = 1
}
fun main() { println(A().hashCode()) }
