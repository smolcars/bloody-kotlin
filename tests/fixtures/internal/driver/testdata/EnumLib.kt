package model

inline fun <reified T : Enum<T>> parse(default: T): (String) -> T = {
    try { enumValueOf<T>(it) } catch (_: IllegalArgumentException) { default }
}
inline fun <reified T : Enum<T>> entries(): () -> Array<T> = { enumValues<T>() }
