// REJECT: 3:11: target label does not denote a function
fun f() {
    first@ second@ {
        { return@first }
        return@second
    }
}
