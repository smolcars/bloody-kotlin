// CASE: Java uses a map and a list of Kotlin
// FILE: lib/Maps.kt
package lib

open class Names<V> : HashMap<String, V>()
open class Pairs<K, V : Any> : LinkedHashMap<K, V>()
open class Lists<T> : ArrayList<T>()
abstract class OwnMap<K, V> : AbstractMutableMap<K, List<V>>()

// FILE: lib/Reader.java
package lib;

import java.util.*;

public class Reader {
    public static int sum(Names<Integer> names) {
        int sum = 0;
        for (Map.Entry<String, Integer> e : names.entrySet()) sum += e.getKey().length() * e.getValue();
        for (String key : names.keySet()) sum += key.length();
        for (Integer value : names.values()) sum += value;
        return sum + names.get("a") + names.getOrDefault("b", 7) + names.remove("a");
    }
    public static <K> List<K> keys(Pairs<K, String> pairs) {
        List<K> keys = new ArrayList<K>();
        for (Map.Entry<K, String> e : pairs.entrySet()) if (!e.getValue().isEmpty()) keys.add(e.getKey());
        return keys;
    }
    public static String first(Lists<String> list) { return list.remove(0).trim() + list.get(0).trim(); }
    public static int size(OwnMap<String, String> map) {
        int size = 0;
        for (List<String> values : map.values()) size += values.size();
        return size;
    }
}

// FILE: Main.kt
import lib.*

fun main() {
    println(Reader.sum(Names<Int>().apply { put("a", 1); put("bc", 2) }))
    println(Reader.keys(Pairs<Char, String>().apply { put('x', "1"); put('y', "") }))
    println(Reader.first(Lists<String>().apply { add(" a "); add(" b ") }))
    println(Reader.size(object : OwnMap<String, String>() {
        override val entries = mutableSetOf<MutableMap.MutableEntry<String, List<String>>>(java.util.AbstractMap.SimpleEntry("a", listOf("b", "c")))
        override fun put(key: String, value: List<String>) = null
    }))
}

// CASE: the signatures that reflection shows
// FILE: Main.kt
open class Names<V> : HashMap<String, V>()
open class Sorted<K : Comparable<K>> : java.util.TreeMap<K, List<K>>()
abstract class OwnMap<K, V> : java.util.AbstractMap<K, V>()
abstract class Given<K, V> : MutableMap<K, V>
open class Lists<T : CharSequence> : ArrayList<T>()
abstract class Own<T> : AbstractMutableList<List<T>>()

fun show(of: Class<*>, vararg names: String) {
    of.declaredMethods.filter { it.name in names }.map { it.toGenericString() }.sorted().forEach { println(it) }
}

fun main() {
    val ofMaps = arrayOf("getEntries", "entrySet", "getKeys", "keySet", "getValues", "values", "remove", "getSize", "size")
    for (each in listOf(Names::class.java, Sorted::class.java, OwnMap::class.java, Given::class.java)) show(each, *ofMaps)
    show(Lists::class.java, "removeAt", "remove", "getSize", "size", "contains", "indexOf")
    show(Own::class.java, "removeAt", "remove", "getSize", "size")
}
