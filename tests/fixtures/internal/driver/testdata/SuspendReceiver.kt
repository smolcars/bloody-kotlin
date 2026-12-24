import kotlin.coroutines.*
interface Producer { fun receive(n: Int) }
interface Notify { fun update() }
fun Producer.send() = receive(3)
fun build(block: suspend Producer.() -> Notify): Notify {
    var received: Notify? = null
    block.startCoroutine(object : Producer {
        override fun receive(n: Int) { total += n }
    }, object : Continuation<Notify> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(r: Result<Notify>) { received = r.getOrThrow() }
    })
    return received!!
}
var total = 0
fun main() {
    val callback = build {
        object : Notify {
            override fun update() {
                receive(2)
                send()
            }
        }
    }
    callback.update()
    check(total == 5)
}
