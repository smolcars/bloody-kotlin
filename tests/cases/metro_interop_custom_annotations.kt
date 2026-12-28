// PLUGIN: metro
// OPTIONS: -P $METRO:custom-inject=app/MyInject -P $METRO:custom-provider=app/MyProvider -P $METRO:custom-qualifier=app/MyQualifier
// WITH: KC_METRO_INTEROP_CP
// PRINTS: q 2
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
annotation class MyInject
annotation class MyQualifier
interface MyProvider<T> { fun get(): T }
class A @MyInject constructor(@MyQualifier val s: String, val p: MyProvider<Int>)
@DependencyGraph interface G { val a: A
@Provides @MyQualifier fun s(): String = "q"
@Provides fun n(): Int = 2 }
fun main() { val a = createGraph<G>().a; println("${a.s} ${a.p.get()}") }
