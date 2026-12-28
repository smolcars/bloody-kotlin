// Code in classes further in calls the local function of a method, which uses the method's `this`.
interface R { fun go(): Int }
fun twoObjects(): R = object : R {
    val k = 1
    override fun go(): Int {
        fun h() = k
        return object : R {
            override fun go() = object : R { override fun go() = h() }.go()
        }.go()
    }
}
fun threeObjects(n: Int): R = object : R {
    val k = n
    override fun go(): Int {
        fun h(x: Int = 1) = k + n + x
        return object : R {
            override fun go() = object : R {
                override fun go() = object : R { override fun go() = h() + h(5) }.go()
            }.go()
        }.go()
    }
}
fun localClass(): R = object : R {
    val k = 2
    override fun go(): Int {
        fun h() = k
        class L : R {
            override fun go() = object : R { override fun go() = h() }.go()
        }
        return L().go()
    }
}
class Holder(val q: Int) {
    fun ofClass(): R {
        fun h() = q
        return object : R {
            override fun go() = object : R { override fun go() = h() }.go()
        }
    }
    fun aroundObject(): R = object : R {
        override fun go(): Int {
            fun h() = q
            return object : R {
                override fun go() = object : R { override fun go() = h() }.go()
            }.go()
        }
    }
    fun inLambda(): R {
        fun h() = q
        return object : R {
            override fun go(): Int {
                val f = { object : R { override fun go() = h() + 1 } }
                return f().go()
            }
        }
    }
}
interface Face {
    val q: Int
    fun p(n: Int): Int {
        fun h(x: Int, y: Int = 10) = x + y + q
        return object : R {
            override fun go() = h(n) + object : R { override fun go() = h(n, 20) }.go()
        }.go()
    }
}
@JvmInline
value class Value(val v: Int) {
    fun m(): R {
        fun h(x: Int) = x + v
        return object : R {
            override fun go() = h(1) + object : R { override fun go() = h(2) }.go()
        }
    }
}
fun lambdaInLocal(): R = object : R {
    val k = 3
    override fun go(): Int {
        fun outer(n: Int): Int {
            if (n == 0) return k
            return object : R {
                override fun go(): Int {
                    fun inner(): Int {
                        val f = { outer(n - 1) + 1 }
                        return f()
                    }
                    return inner()
                }
            }.go()
        }
        return outer(2)
    }
}
fun main() {
    println("${twoObjects().go()} ${threeObjects(7).go()} ${localClass().go()}")
    println("${Holder(4).ofClass().go()} ${Holder(5).aroundObject().go()} ${Holder(6).inLambda().go()}")
    println("${object : Face { override val q = 3 }.p(1)} ${Value(7).m().go()} ${lambdaInLocal().go()}")
}
