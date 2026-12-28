// CASE: an empty intersection of a vararg reference's array and a variable's upper bound
// NAMES:
interface In<in U>
fun <T2> myMap2(v: In<T2>, x: (T2) -> Unit): T2 = TODO()
fun ofString(vararg args: String) {}
fun ofAny(vararg args: Any) {}
fun ofInt(vararg args: Int) {}
fun f(s: In<String>, a: In<Any>, i: In<Int>, as_: In<Array<String>>, ai: In<Array<Int>>, ia: In<IntArray>) {
    myMap2(s, ::ofString)
    myMap2(a, ::ofAny)
    myMap2(i, ::ofInt)
    myMap2(as_, ::ofString)
    myMap2(ai, ::ofInt)
    myMap2(ia, ::ofInt)
}
