private fun CharSequence.initial(): Char = get(0)
fun main() { check("works".initial() == 'w') }
