// REJECT: ambig
// Neither of the two smart casts comes first.
interface InContext { context(_: String) val x: Int }
interface Plain { val x: Any }
fun read(t: Any): Any = with("") { if (t is Plain && t is InContext) t.x else 0 }
fun main() {}
