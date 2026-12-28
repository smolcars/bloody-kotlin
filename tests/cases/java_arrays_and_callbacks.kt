// FILE: lib/Matrix.java
public abstract class Matrix {
    public abstract void select(@org.jetbrains.annotations.NotNull String[] entries);
    protected int load(int[][][] parts) { return parts[0][0][0]; }
}
// FILE: lib/Player.java
public class Player<T extends Player.Track> {
    public interface Track {}
    public interface Callback<R> { void got(R r); }
    public static <U> void observe(Callback<U> callback) {}
    public Player(T source, Callback<Player<T>> callback) { callback.got(this); }
}
// FILE: lib/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.PARAMETER)
public @interface NotNull {}
// FILE: Main.kt
// CASE: arrays
class Impl : Matrix() {
    override fun select(entries: Array<String?>) { entries[0] = "ok" }
    override fun load(parts: Array<out Array<out IntArray>>): Int = super.load(parts)
    fun verify() {
        val data = arrayOfNulls<String>(1)
        select(data)
        check(data.first() == "ok")
        check(load(arrayOf(arrayOf(intArrayOf(7)))) == 7)
    }
}
fun main() = Impl().verify()
// CASE: callback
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
// CASE: nullable values
// REJECT: type mismatch
// REJECT: only safe
class Track : Player.Track
class Different : Player.Track
class Wrong : Player.Callback<Player<Different>> {
    override fun got(r: Player<Different>) {}
    fun load() = Player<Track?>(Track(), this)
}
fun unsafe() {
    Player.observe<String?> { it.length }
}
fun unsafeBranch(flag: Boolean) {
    Player.observe<String?>(if (flag)
        ({ it.length })
    else
        ({ it.length }))
    Player.observe<String?>(when (flag) {
        true -> ({ it.length })
        false -> ({ it.length })
    })
}
fun unsafeTry() {
    Player.observe<String?>(try {
        { it.length }
    } catch (e: Exception) {
        { it.length }
    })
}
