package fields
data class Local internal constructor(val x: Int)
data class Hidden private constructor(val x: String)
@ExposedCopyVisibility data class Exposed private constructor(val x: Int)
@ConsistentCopyVisibility data class Named internal constructor(val x: Int)
data class Public(val x: Int)
