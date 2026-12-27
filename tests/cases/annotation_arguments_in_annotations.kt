// Annotations in an annotation's argument are read once for each, however deep they are, and `[1]` isn't
// a call of a function that is named arrayOf.
@Target(AnnotationTarget.EXPRESSION, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY) @Retention(AnnotationRetention.SOURCE) annotation class Deep(val n: Int)
@Retention(AnnotationRetention.RUNTIME) annotation class Numbers(val n: IntArray)

@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(@Deep(1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) 1) fun deep() = "deep"

fun main() {
    class Local {
        @Numbers([1]) fun arrayOf() = 42
        @Numbers([2, 3]) val arrayOf get() = 43
        @Numbers(kotlin.intArrayOf(4)) val intArrayOf get() = 44
        @Numbers([1 shl 2]) fun shl() = 45
    }
    println("${deep()} ${Local().arrayOf()} ${Local().arrayOf} ${Local().intArrayOf} ${Local().shl()}")
    println(Local::class.java.getMethod("arrayOf").getAnnotation(Numbers::class.java).n.toList())
}
