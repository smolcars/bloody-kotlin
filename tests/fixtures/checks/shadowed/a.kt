val Collection<*>.size: Int get() = 0 // WARNING EXTENSION_SHADOWED_BY_MEMBER
val <K, V> Map<K, V>.size: Int get() = 0 // WARNING EXTENSION_SHADOWED_BY_MEMBER
val <T> MutableList<T>.size: Int get() = 0 // WARNING EXTENSION_SHADOWED_BY_MEMBER
val <T> Iterable<T>.size: Int get() = 0
val java.util.ArrayList<String>.size: Int get() = 0 // WARNING EXTENSION_SHADOWED_BY_MEMBER
val CharSequence.length: Int get() = 0 // WARNING EXTENSION_SHADOWED_BY_MEMBER
val StringBuilder.length: Int get() = 0 // WARNING EXTENSION_SHADOWED_BY_MEMBER
