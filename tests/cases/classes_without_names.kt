// REJECT: 1:6: data class must have at least one primary constructor parameter
data class {}
data interface {}
fun f() {
    enum class { A }
}
fun g() {
    class { object B }
}
