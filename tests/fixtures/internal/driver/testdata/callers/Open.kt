package nav
fun open(list: List<String>, item: String): String = list.first() + item
fun openOther(item: String, list: List<String>, saved: Boolean = false): String = if (saved) item else list.first()
