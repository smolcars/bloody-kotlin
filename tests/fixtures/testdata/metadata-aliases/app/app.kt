@file:Suppress("DEPRECATION")
package app

import lib.*

typealias Own<T> = Holder<@B T>
typealias OfOwn<T> = List<Own<T>>

fun plain(x: Plain<@A("use") String>) {}
fun old(x: Old<@A("use") String>) {}
fun pin(x: Pin<@A("use") String>) {}
fun own(x: Own<@A("use") String>) {}
fun ofOwn(x: OfOwn<String>) {}
