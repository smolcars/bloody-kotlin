// The container of a repeatable Java annotation, named by the class it is
// nested in: its own annotation, another class, a class around both, a
// superclass and one of another package with an import or its whole name.
// FILE: p/Own.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Own.List.class)
public @interface Own {
    String value();

    @Retention(RetentionPolicy.RUNTIME)
    @interface List { Own[] value(); }
}
// FILE: p/Holder.java
package p;

import java.lang.annotation.*;

public class Holder {
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Sisters { Sister[] value(); }

    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(Holder.Sisters.class)
    public @interface Sister { String value(); }

    public static class Deep {
        @Retention(RetentionPolicy.RUNTIME)
        public @interface All { Other[] value(); }
    }

    @Retention(RetentionPolicy.RUNTIME)
    public @interface Fars { q.Far[] value(); }
}
// FILE: p/Heir.java
package p;

public class Heir extends Holder {}
// FILE: p/Other.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Heir.Deep.All.class)
public @interface Other { String value(); }
// FILE: q/Far.java
package q;

import java.lang.annotation.*;
import p.Holder;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Holder.Fars.class)
public @interface Far { String value(); }
// FILE: q/Whole.java
package q;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(q.Whole.Wholes.class)
public @interface Whole {
    String value();

    @Retention(RetentionPolicy.RUNTIME)
    @interface Wholes { Whole[] value(); }
}
// FILE: Main.kt
import p.Holder.Sister
import p.Other
import p.Own
import q.Far
import q.Whole

@Own("1") @Own("2")
@Sister("3") @Sister("4")
@Other("5") @Other("6")
@Far("7") @Far("8")
@Whole("9") @Whole("10")
class Target

fun main() {
    val target = Target::class.java
    println(target.getAnnotationsByType(Own::class.java).map { it.value })
    println(target.getAnnotationsByType(Sister::class.java).map { it.value })
    println(target.getAnnotationsByType(Other::class.java).map { it.value })
    println(target.getAnnotationsByType(Far::class.java).map { it.value })
    println(target.getAnnotationsByType(Whole::class.java).map { it.value })
    println(target.annotations.map { it.annotationClass.java.name })
}
