// A smart cast to another integer type can only be a null. The code still has to pass
// the JVM's verification. Each function has a class of its own, so that each is verified.

object Unsigned {
    fun pick(x: UInt?, y: UInt): UInt { x as ULong?; return x ?: y }
}

object Signed {
    fun pick(x: Int?, y: Int): Int { x as Long?; return x ?: y }
}

object Small {
    fun pick(x: Byte?, y: Byte): Byte { x as Short?; return x ?: y }
}

object Bounded {
    fun <T : Int?> pick(x: T, y: T): T { x as Long?; return x ?: y }
}

object Wide {
    fun <T : Long?> pick(x: T, y: T): T { x as Int?; return x ?: y }
}

object Nested {
    fun <T : Int?, U : T> pick(x: U, y: U): U { x as Long?; return x ?: y }
}

object UnsignedBounded {
    fun <T : UInt?> pick(x: T, y: T): T { x as ULong?; return x ?: y }
}

object UnsignedNullable {
    fun <T : ULong> pick(x: T?, y: T): T { x as UInt?; return x ?: y }
}

object Branch {
    fun <T : Int?> pick(x: T, y: T, c: Boolean): T { x as Long?; return if (c) x else y }
}

object UnsignedBranch {
    fun <T : UInt?> pick(x: T, y: T, c: Boolean): T { x as ULong?; return if (c) x else y }
}

fun main() {
    println(Unsigned.pick(null, 1u))
    println(Signed.pick(null, 2))
    println(Small.pick(null, 3))
    println(Bounded.pick<Int?>(null, 4))
    println(Bounded.pick<Int?>(null, null))
    println(Wide.pick<Long?>(null, 5L))
    println(Nested.pick<Int?, Int?>(null, 6))
    println(UnsignedBounded.pick<UInt?>(null, 7u))
    println(UnsignedNullable.pick<ULong>(null, 8u))
    println(Branch.pick<Int?>(null, 9, false))
    println(Branch.pick<Int?>(null, 9, true))
    println(UnsignedBranch.pick<UInt?>(null, 10u, false))
}
