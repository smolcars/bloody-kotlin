@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
package lib

class Holder<T>(val value: T)

typealias Plain<T> = Holder<T>
typealias Pin<T> = Holder<@kotlin.internal.Exact T>

@Deprecated("old")
typealias Old<T> = Holder<T>
