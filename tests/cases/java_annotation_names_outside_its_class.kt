// What a Java annotation class's own annotations name is looked up around the
// class, not in it, and a whole name goes on with inherited classes.
// FILE: p/Box.java
package p;

import java.lang.annotation.*;

public class Box {
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Items { Item[] value(); }
}
// FILE: p/Item.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Box.Items.class)
public @interface Item {
    String value();

    @interface Box {
        @interface Items { Item[] value(); }
    }
}
// FILE: p/Holder.java
package p;

import java.lang.annotation.*;

public class Holder {
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Thirds { Third[] value(); }
}
// FILE: p/Heir.java
package p;

public class Heir extends Holder {}
// FILE: p/Third.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(p.Heir.Thirds.class)
public @interface Third { String value(); }
// FILE: p/Reader.java
package p;

public class Reader {
    public static p.Heir.Thirds read(Class<?> c) { return c.getAnnotation(p.Heir.Thirds.class); }
}
// FILE: Main.kt
import p.Item
import p.Reader
import p.Third

@Item("1") @Item("2")
@Third("3") @Third("4")
class Target

fun main() {
    val target = Target::class.java
    println(target.annotations.map { it.annotationClass.java.name })
    println(target.getAnnotationsByType(Item::class.java).map { it.value })
    println(Reader.read(target).value.map { it.value })
}
