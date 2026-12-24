class Service { fun enabled(code: String) = code == "en" }
class State(private val service: Service) {
    private val info = "en" to service.enabled("en")
    val enabled = info.second
}
fun main() { check(State(Service()).enabled) }
