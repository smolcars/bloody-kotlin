@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
package lib

@Target(AnnotationTarget.TYPE)
annotation class A(val name: String)

@Target(AnnotationTarget.TYPE)
annotation class B

class Holder<T>(val value: T)

typealias Plain<T> = Holder<T>
typealias Pin<T> = Holder<@kotlin.internal.Exact T>

@Deprecated("old")
typealias Old<T> = Holder<T>
