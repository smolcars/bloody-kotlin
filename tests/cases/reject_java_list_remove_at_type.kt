// REJECT: return type of 'removeAt' is not a subtype of the return type of the overridden member 'removeAt'
class Bag : ArrayList<Int>() { override fun removeAt(index: Int): Boolean = true }

fun main() {}
