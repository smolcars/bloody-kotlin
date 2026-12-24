class Wrapper<T>
fun nullable(type: Class<String?>): Class<out String> = type
fun unrelated(type: Class<out String?>): Class<out Number> = type
fun kotlinOnly(type: Wrapper<out String?>): Wrapper<out String> = type
