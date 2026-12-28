// CASE: plain
// NAMES:
abstract class Parent {
    companion object {
        protected fun log() {}
    }
}

class Child : Parent() {
    fun f() = log()
}
// CASE: generic
// MESSAGES: -Xrender-internal-diagnostic-names
abstract class Parent<T> {
    companion object {
        protected fun log() {}
    }
}

class Child : Parent<String>() {
    fun f() = log()
}
