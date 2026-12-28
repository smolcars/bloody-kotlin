// The T of `Class<in T>` is known only as a captured type.

import kotlin.reflect.KClass

open class Builder {
    fun <T : Any> tag(type: KClass<T>, tag: T?) = "k $tag"
    open fun <T> tag(type: Class<in T>, tag: T?) = tag(type.kotlin, tag)
}

fun main() {
    println(Builder().tag(String::class.java, "s"))
}
