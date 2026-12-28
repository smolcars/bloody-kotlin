// The names of internal members have the module's.
internal fun function() = 1
class Members {
    internal fun function() = 1
    internal var property = 2
    @PublishedApi internal fun published() = 3
}
