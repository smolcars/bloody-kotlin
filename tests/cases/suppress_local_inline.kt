// @Suppress("NOT_YET_SUPPORTED_LOCAL_INLINE_FUNCTION") applies to local functions inside an enclosing function, class, or file.
// CASE: enclosing function and class
@Suppress("NOT_YET_SUPPORTED_LOCAL_INLINE_FUNCTION")
fun inFunction(x: Int): Int {
    inline fun add(y: Int) = x + y
    return add(1)
}
@Suppress("NOT_YET_SUPPORTED_LOCAL_INLINE_FUNCTION")
class Holder(val base: Int) {
    fun run(x: Int): Int {
        inline fun step(y: Int) = base + x + y
        return step(2)
    }
}
fun main() {
    println("${inFunction(3)} ${Holder(10).run(4)}")
}
// CASE: file level
@file:Suppress("NOT_YET_SUPPORTED_LOCAL_INLINE_FUNCTION")
fun atFile(x: Int): Int {
    inline fun twice(y: Int) = y * 2
    return twice(x)
}
fun main() {
    println(atFile(7))
}
