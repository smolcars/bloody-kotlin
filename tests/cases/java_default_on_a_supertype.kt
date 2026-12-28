// OPTIONS: -Xjsr305=strict
// REJECT: only safe (?.)
// JSR-305's default in an annotation on a supertype holds for its type arguments.
fun length(maybe: lib.MaybeText) = maybe.get().length

// FILE: lib/lib/Library.kt
package lib

class Library

// FILE: lib/javax/annotation/Nonnull.java
package javax.annotation;

import java.lang.annotation.*;
import javax.annotation.meta.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface Nonnull {
    When when() default When.ALWAYS;
}

// FILE: lib/javax/annotation/meta/When.java
package javax.annotation.meta;

public enum When { ALWAYS, UNKNOWN, MAYBE, NEVER }

// FILE: lib/javax/annotation/meta/TypeQualifierDefault.java
package javax.annotation.meta;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface TypeQualifierDefault {
    ElementType[] value();
}

// FILE: lib/lib/NullableApi.java
package lib;

import java.lang.annotation.*;
import javax.annotation.Nonnull;
import javax.annotation.meta.*;

@Target(ElementType.TYPE_USE)
@Retention(RetentionPolicy.RUNTIME)
@Nonnull(when = When.MAYBE)
@TypeQualifierDefault(ElementType.TYPE_USE)
public @interface NullableApi {}

// FILE: lib/lib/MaybeText.java
package lib;

public interface MaybeText extends java.util.function.@NullableApi Supplier<String> {}
