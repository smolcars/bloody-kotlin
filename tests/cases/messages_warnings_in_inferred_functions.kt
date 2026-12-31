// MESSAGES: -Werror
// A function that doesn't fit is the first to need the type of `value`, which is checked once. Its warning stays when the arguments are checked again.
class Log { fun show(x: String) = -2 }
fun Log.show(x: Int) = x
fun start(b: Boolean) = Log().show(if (b) value() else 0)
fun value() = (1 as Int??) ?: 3
