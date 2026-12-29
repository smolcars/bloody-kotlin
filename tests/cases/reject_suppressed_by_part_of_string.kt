// REJECT: Main.kt:5:5: 'public' function exposes its
// Only a whole string suppresses an error. This one is "E".
private class Secret

@Suppress(("EXPOSED_FUNCTION_" + ("RETURN_TYPE"))[0].toString())
fun leak(): Secret = Secret()
