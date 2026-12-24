class Audio : Player.Track
class Listener : Player.Callback<Player<Audio>> {
    var received = false
    override fun got(r: Player<Audio>) { received = true }
    fun run() = Player<Audio?>(Audio(), this)
}
fun observe(flag: Boolean) {
    Player.observe<String?>(if (flag) ({ it?.length }) else ({ it?.length }))
}
fun main() {
    observe(true)
    observe(false)
    val listener = Listener()
    listener.run()
    check(listener.received)
}
