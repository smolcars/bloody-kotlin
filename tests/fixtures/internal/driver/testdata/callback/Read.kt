class Reader : Defaults
fun main() {
    val meter: Meter = Reader()
    check(meter.timestamp == 13L)
    check(meter.samples.single() == "sample")
}
