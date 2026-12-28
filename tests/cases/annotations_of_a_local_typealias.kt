// NAMES:
annotation class Anno
fun t() {
    @Anno typealias B1 = Anno
    val b = @Anno typealias B = Anno
}
