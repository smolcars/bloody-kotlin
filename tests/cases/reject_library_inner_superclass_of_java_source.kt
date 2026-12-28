// REJECT: type mismatch: inferred type is Int but String! was expected
// FILE: lib/p/Table.java
package p;
public class Table<K> {
    public K key;
    public class View { public void put(K k) { key = k; } }
    public class Cursor {}
    public class KeyCursor extends Cursor {}
}
// FILE: lib/p/Library.kt
package p

class Library
// FILE: SubTable.java
import p.Table;
public class SubTable extends Table<String> {
    public class MyCursor extends KeyCursor { public View view() { return new View(); } }
}
// FILE: Main.kt
fun main() {
    val table = SubTable()
    // The superclass of KeyCursor is an inner class too. View was the error type then, which takes anything.
    table.MyCursor().view().put(1)
    println(table.key.length)
}
