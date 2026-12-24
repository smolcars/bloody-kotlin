class Change<T> : Events.Signal<T>() {
    var seen = false
    override fun setValue(t: T?) {
        seen = true
        super.setValue(t)
    }
    fun clear() { value = null }
}
fun main() {
    val obj = Change<String>()
    obj.clear()
    check(obj.seen && obj.value == null)
}
