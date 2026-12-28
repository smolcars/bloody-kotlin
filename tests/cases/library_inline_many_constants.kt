// FILE: lib/Lib.kt
package lib

// A copied class with so many constants that some have numbers of two bytes.
inline fun <reified T> many(crossinline show: (Any?) -> String): (Any?) -> List<String> = { v ->
    val list = ArrayList<String>()
    if (v is T) list += "text number 0" else list += "other number 0"
    if (v is T) list += "text number 1" else list += "other number 1"
    if (v is T) list += "text number 2" else list += "other number 2"
    if (v is T) list += "text number 3" else list += "other number 3"
    if (v is T) list += "text number 4" else list += "other number 4"
    if (v is T) list += "text number 5" else list += "other number 5"
    if (v is T) list += "text number 6" else list += "other number 6"
    if (v is T) list += "text number 7" else list += "other number 7"
    if (v is T) list += "text number 8" else list += "other number 8"
    if (v is T) list += "text number 9" else list += "other number 9"
    if (v is T) list += "text number 10" else list += "other number 10"
    if (v is T) list += "text number 11" else list += "other number 11"
    if (v is T) list += "text number 12" else list += "other number 12"
    if (v is T) list += "text number 13" else list += "other number 13"
    if (v is T) list += "text number 14" else list += "other number 14"
    if (v is T) list += "text number 15" else list += "other number 15"
    if (v is T) list += "text number 16" else list += "other number 16"
    if (v is T) list += "text number 17" else list += "other number 17"
    if (v is T) list += "text number 18" else list += "other number 18"
    if (v is T) list += "text number 19" else list += "other number 19"
    if (v is T) list += "text number 20" else list += "other number 20"
    if (v is T) list += "text number 21" else list += "other number 21"
    if (v is T) list += "text number 22" else list += "other number 22"
    if (v is T) list += "text number 23" else list += "other number 23"
    if (v is T) list += "text number 24" else list += "other number 24"
    if (v is T) list += "text number 25" else list += "other number 25"
    if (v is T) list += "text number 26" else list += "other number 26"
    if (v is T) list += "text number 27" else list += "other number 27"
    if (v is T) list += "text number 28" else list += "other number 28"
    if (v is T) list += "text number 29" else list += "other number 29"
    if (v is T) list += "text number 30" else list += "other number 30"
    if (v is T) list += "text number 31" else list += "other number 31"
    if (v is T) list += "text number 32" else list += "other number 32"
    if (v is T) list += "text number 33" else list += "other number 33"
    if (v is T) list += "text number 34" else list += "other number 34"
    if (v is T) list += "text number 35" else list += "other number 35"
    if (v is T) list += "text number 36" else list += "other number 36"
    if (v is T) list += "text number 37" else list += "other number 37"
    if (v is T) list += "text number 38" else list += "other number 38"
    if (v is T) list += "text number 39" else list += "other number 39"
    if (v is T) list += "text number 40" else list += "other number 40"
    if (v is T) list += "text number 41" else list += "other number 41"
    if (v is T) list += "text number 42" else list += "other number 42"
    if (v is T) list += "text number 43" else list += "other number 43"
    if (v is T) list += "text number 44" else list += "other number 44"
    if (v is T) list += "text number 45" else list += "other number 45"
    if (v is T) list += "text number 46" else list += "other number 46"
    if (v is T) list += "text number 47" else list += "other number 47"
    if (v is T) list += "text number 48" else list += "other number 48"
    if (v is T) list += "text number 49" else list += "other number 49"
    if (v is T) list += "text number 50" else list += "other number 50"
    if (v is T) list += "text number 51" else list += "other number 51"
    if (v is T) list += "text number 52" else list += "other number 52"
    if (v is T) list += "text number 53" else list += "other number 53"
    if (v is T) list += "text number 54" else list += "other number 54"
    if (v is T) list += "text number 55" else list += "other number 55"
    if (v is T) list += "text number 56" else list += "other number 56"
    if (v is T) list += "text number 57" else list += "other number 57"
    if (v is T) list += "text number 58" else list += "other number 58"
    if (v is T) list += "text number 59" else list += "other number 59"
    if (v is T) list += "text number 60" else list += "other number 60"
    if (v is T) list += "text number 61" else list += "other number 61"
    if (v is T) list += "text number 62" else list += "other number 62"
    if (v is T) list += "text number 63" else list += "other number 63"
    if (v is T) list += "text number 64" else list += "other number 64"
    if (v is T) list += "text number 65" else list += "other number 65"
    if (v is T) list += "text number 66" else list += "other number 66"
    if (v is T) list += "text number 67" else list += "other number 67"
    if (v is T) list += "text number 68" else list += "other number 68"
    if (v is T) list += "text number 69" else list += "other number 69"
    list += T::class.java.simpleName
    list += try { show(v as T) } catch (e: ClassCastException) { "T" } catch (e: NullPointerException) { "null" }
    list += { "${v is T?} ${(v as? T) != null} ${T::class.java.name}" }()
    list
}
// FILE: Main.kt
package app

import lib.*

inline fun <reified S> again() = many<S> { "again $it" }
fun main() {
    for (v in listOf("s", 1, null)) {
        println(many<String> { "<$it>" }(v).takeLast(5)); println(again<Int>()(v).takeLast(5)); println(again<List<Int>?>()(v).hashCode())
    }
}
