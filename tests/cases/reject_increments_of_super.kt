// CASE: abstract
// NAMES:
class Counter {
    operator fun inc() = Counter()
    operator fun dec() = Counter()
    operator fun plus(more: Int) = Counter()
}

abstract class Base { abstract var x: Counter }

class Child : Base() {
    override var x = Counter()
    fun run() {
        --super.x
        super.x++
        super.x += 1
        println(++super.x)
        println(super.x--)
    }
}

// CASE: other errors
// NAMES:
class Counter {
    operator fun inc() = Counter()
    operator fun plus(more: Int) = Counter()
}
class Wrong {
    operator fun inc() = "text"
    operator fun plus(more: Int) = "text"
}

abstract class Base {
    abstract var x: Counter
    open var wrong = Wrong()
}

class Child : Base() {
    override var x = Counter()
    fun run() {
        ++super.wrong
        super.wrong++
        super.wrong += 1
        super.x += "text"
        super.x += missing
        super.x += kotlin.run { ++super.x; 1 }
        val text: String = ++super.x
    }
}

// CASE: setters
// REJECT: cannot assign to 'hidden': the setter is
// REJECT: val cannot be reassigned
class Counter {
    operator fun inc() = Counter()
}

open class Base {
    var hidden = Counter()
        private set
    val fixed = Counter()
}

class Child : Base() {
    fun run() {
        ++super.hidden
        super.hidden++
        ++super.fixed
        super.fixed++
    }
}

// CASE: operators
// REJECT: type mismatch: inferred type is
// REJECT: assignment operators ambiguity
class Counter {
    operator fun plus(more: Counter) = "text"
}
class Either {
    operator fun plus(more: Int) = Either()
    operator fun plusAssign(more: Int) {}
}

open class Base {
    open var x = Counter()
    open var either = Either()
}

class Child : Base() {
    fun run() {
        super.x += "text"
        super.x += Counter()
        super.either += 1
    }
}
