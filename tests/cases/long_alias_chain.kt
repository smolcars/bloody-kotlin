// A long chain of type aliases, each with the arguments of the next one swapped, compiles at once,
// and so does one whose aliases are annotated.
@Target(AnnotationTarget.TYPE) @Repeatable annotation class Mark(val n: Int)

typealias A0<X, Y> = Pair<X, Y>
typealias A1<X, Y> = A0<Y, X>
typealias A2<X, Y> = A1<Y, X>
typealias A3<X, Y> = A2<Y, X>
typealias A4<X, Y> = A3<Y, X>
typealias A5<X, Y> = A4<Y, X>
typealias A6<X, Y> = A5<Y, X>
typealias A7<X, Y> = A6<Y, X>
typealias A8<X, Y> = A7<Y, X>
typealias A9<X, Y> = A8<Y, X>
typealias A10<X, Y> = A9<Y, X>
typealias A11<X, Y> = A10<Y, X>
typealias A12<X, Y> = A11<Y, X>
typealias A13<X, Y> = A12<Y, X>
typealias A14<X, Y> = A13<Y, X>
typealias A15<X, Y> = A14<Y, X>
typealias A16<X, Y> = A15<Y, X>
typealias A17<X, Y> = A16<Y, X>
typealias A18<X, Y> = A17<Y, X>
typealias A19<X, Y> = A18<Y, X>
typealias A20<X, Y> = A19<Y, X>
typealias A21<X, Y> = A20<Y, X>
typealias A22<X, Y> = A21<Y, X>
typealias A23<X, Y> = A22<Y, X>
typealias A24<X, Y> = A23<Y, X>
typealias A25<X, Y> = A24<Y, X>
typealias A26<X, Y> = A25<Y, X>
typealias A27<X, Y> = A26<Y, X>
typealias A28<X, Y> = A27<Y, X>
typealias A29<X, Y> = A28<Y, X>
typealias A30<X, Y> = A29<Y, X>

typealias M0 = @Mark(0) String
typealias M1 = @Mark(1) M0
typealias M2 = @Mark(2) M1
typealias M3 = @Mark(3) M2
typealias M4 = @Mark(4) M3
typealias M5 = @Mark(5) M4
typealias M6 = @Mark(6) M5
typealias M7 = @Mark(7) M6
typealias M8 = @Mark(8) M7
typealias M9 = @Mark(9) M8
typealias M10 = @Mark(10) M9
typealias M11 = @Mark(11) M10
typealias M12 = @Mark(12) M11
typealias M13 = @Mark(13) M12
typealias M14 = @Mark(14) M13
typealias M15 = @Mark(15) M14
typealias M16 = @Mark(16) M15
typealias M17 = @Mark(17) M16
typealias M18 = @Mark(18) M17
typealias M19 = @Mark(19) M18
typealias M20 = @Mark(20) M19
typealias M21 = @Mark(21) M20
typealias M22 = @Mark(22) M21
typealias M23 = @Mark(23) M22
typealias M24 = @Mark(24) M23
typealias M25 = @Mark(25) M24
typealias M26 = @Mark(26) M25
typealias M27 = @Mark(27) M26
typealias M28 = @Mark(28) M27
typealias M29 = @Mark(29) M28
typealias M30 = @Mark(30) M29

class Holder(val pair: A30<Int, String>, val text: M30) {
    fun swapped(other: A29<Int, String>): A30<Int, List<A30<Long, M30>>> = other.first.length to listOf(1L to text)
}

fun main() {
    val holder = Holder(1 to "a", "b")
    println(holder.pair)
    println(holder.text)
    println(holder.swapped("c" to 2))
}
