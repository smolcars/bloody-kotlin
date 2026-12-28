// MESSAGES:
// A delegated property uses its delegate where it is written, not where the property's accessors read it.
package p

import kotlin.reflect.KProperty

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class New { var x = 1 }
class Del<T> {
    operator fun getValue(thisRef: Any?, prop: KProperty<*>): Int = 1
    operator fun setValue(thisRef: Any?, prop: KProperty<*>, v: Int) {}
}
@OptIn(Fresh::class) fun make(): Del<New> = Del()
@OptIn(Fresh::class) fun maybe(): New? = New()

val x by make()
class C { var y by make() }
fun local(): Int { val z by make(); return z + x }
fun safe() { maybe()?.x = 1; maybe()?.x++ }
