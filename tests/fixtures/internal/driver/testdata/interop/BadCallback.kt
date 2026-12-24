class Track : Player.Track
class Different : Player.Track
class Wrong : Player.Callback<Player<Different>> {
    override fun got(r: Player<Different>) {}
    fun load() = Player<Track?>(Track(), this) // ERROR type mismatch
}
fun unsafe() {
    Player.observe<String?> { it.length } // ERROR only safe
}
fun unsafeBranch(flag: Boolean) {
    Player.observe<String?>(if (flag)
        ({ it.length }) // ERROR only safe
    else
        ({ it.length })) // ERROR only safe
    Player.observe<String?>(when (flag) {
        true -> ({ it.length }) // ERROR only safe
        false -> ({ it.length }) // ERROR only safe
    })
}
fun unsafeTry() {
    Player.observe<String?>(try {
        { it.length } // ERROR only safe
    } catch (e: Exception) {
        { it.length } // ERROR only safe
    })
}
