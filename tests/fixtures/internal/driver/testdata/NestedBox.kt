class Box<T>(val action: (T) -> Unit)
fun <T> runBlock(f: () -> T) = f()
fun accept(boxes: List<Box<String>>) = boxes.single().action("OK")
fun main() {
    var length = 0
    accept(listOf(runBlock { Box { item -> length = item.length } }))
    check(length == 2)
}
