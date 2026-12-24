class Scope
class Machine { fun run(s: Scope) = "ok" }
fun launch(body: Scope.() -> String) = Scope().body()
fun Machine.start() = launch { run(this) }
fun main() { check(Machine().start() == "ok") }
