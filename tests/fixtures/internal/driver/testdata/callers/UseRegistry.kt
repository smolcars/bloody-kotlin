import registry.*
fun main() {
    val n = Registry(names = map(1 to "test"), labels = map(Small() to "label"))
    check(n.labels.value.read()=="label")
}
