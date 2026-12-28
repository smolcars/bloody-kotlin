// REJECT: ByteArray?
// What `put` of a map returns can be missing, also if a Java class overrides it for arrays.
// FILE: Arrays.java
import java.util.HashMap;
public class Arrays extends HashMap<String, byte[]> {
    @Override public byte[] put(String key, byte[] value) { return super.put(key, value); }
}
// FILE: Main.kt
fun main() {
    val old: ByteArray = Arrays().put("a", byteArrayOf(1))
    println(old.size)
}
