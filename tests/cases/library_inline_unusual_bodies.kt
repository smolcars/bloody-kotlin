// FILE: lib/Lib.kt
package lib

// Names and sizes that the bodies of inline functions rarely have.
inline fun `a b-c`(`the value`: Int, `do it`: (Int) -> Int): Int { val `in between` = `do it`(`the value`); return `in between` + `do it`(2) }
inline fun <reified `T-1` : Any> `is $ it`(value: Any, crossinline `block!`: (`T-1`) -> String): () -> String = { if (value is `T-1`) `block!`(value) else "no ${`T-1`::class.java.simpleName}" }
class `Über-Klasse`(val größe: Int) { inline fun `mal zwei`(f: `Über-Klasse`.() -> Unit): `Über-Klasse` { f(); return object { val neu = `Über-Klasse`(größe * 2) }.neu } }
inline fun many(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Int, p6: Int, p7: Long, p8: Int, p9: Int, p10: Int, p11: Int, p12: Int, p13: Int, p14: Int, p15: Int, p16: Int, p17: Int, p18: Int, p19: Int, p20: Int, p21: Int, p22: Int, p23: Int, p24: Int, p25: Int, p26: Int, p27: Int, p28: Int, p29: Int, p30: Int, p31: Int, p32: Int, p33: Int, p34: Int, p35: Int, p36: Int, p37: Int, p38: Int, p39: Int, p40: Int, p41: Int, p42: Int, p43: Int, p44: Int, p45: Int, p46: Int, p47: Int, p48: Int, p49: Int, p50: Int, p51: Int, p52: Int, p53: Int, p54: Int, p55: Int, p56: Int, p57: Long, p58: Int, p59: Int, p60: Int, p61: Int, p62: Int, p63: Int, p64: Int, p65: Int, p66: Int, p67: Int, p68: Int, p69: Int, p70: Int, p71: Int, p72: Int, p73: Int, p74: Int, p75: Int, p76: Int, p77: Int, p78: Int, p79: Int, p80: Int, p81: Int, p82: Int, p83: Int, p84: Int, p85: Int, p86: Int, p87: Int, p88: Int, p89: Int, p90: Int, p91: Int, p92: Int, p93: Int, p94: Int, p95: Int, p96: Int, p97: Int, p98: Int, p99: Int, p100: Int, p101: Int, p102: Int, p103: Int, p104: Int, p105: Int, p106: Int, p107: Long, p108: Int, p109: Int, p110: Int, p111: Int, p112: Int, p113: Int, p114: Int, p115: Int, p116: Int, p117: Int, p118: Int, p119: Int, p120: Int, p121: Int, p122: Int, p123: Int, p124: Int, p125: Int, p126: Int, p127: Int, p128: Int, p129: Int, block: (Int) -> Int, last: () -> Int): Int {
    var sum = p129
    for (i in 0..2) sum += block(i) + (p57 + p107).toInt()
    return sum + last()
}
inline fun String?.`1$2`(f: (String) -> String?): String = this?.let { f(it) } ?: "null"
// FILE: Main.kt
package app

import lib.*

class `Main$1`
fun early(): Int { many(0, 1, 2, 3, 4, 5, 6, 7L, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57L, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107L, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 123, 124, 125, 126, 127, 128, 129, { if (it == 1) return -7; it }, { 0 }); return 0 }

fun main() {
    println(`a b-c`(5) { it * 3 })
    println(`is $ it`<String>("text") { it + it }()); println(`is $ it`<`Main$1`>(1) { "never" }())
    println(`Über-Klasse`(4).`mal zwei` { println(größe) }.größe)
    println(many(0, 1, 2, 3, 4, 5, 6, 7L, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57L, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107L, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 123, 124, 125, 126, 127, 128, 129, { it * 2 }) { 1000 }); println(early())
    println("x".`1$2` { it + 1 } + null.`1$2` { it } + "y".`1$2` { null })
}
