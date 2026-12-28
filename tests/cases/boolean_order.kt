// The order of Booleans, which kotlinc only computes for a call of `compareTo`.
const val CALLED = false.compareTo(true)

fun order() = "${false < true} ${true <= false} ${true > false} ${false >= true}"

fun called() = "${false.compareTo(true)} $CALLED"

fun main() {
    println(order())
    println(called())
    println("${true && false} ${true || false} ${true == false} ${true != false} ${!true}")
}
