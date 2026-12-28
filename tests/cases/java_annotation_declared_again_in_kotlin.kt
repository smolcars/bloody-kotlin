// NAMES: -Xjsr305=strict
// ONLY OURS: NotNull.kt:8:12: CLASSIFIER_REDECLARATION
// ONLY OURS: main.kt:2:12: UNSAFE_CALL
// ONLY JETBRAINS: NotNull.kt:8:18: CLASSIFIER_REDECLARATION
// ONLY JETBRAINS: main.kt:2:11: UNSAFE_CALL
// FILE: javax/annotation/meta/When.java
package javax.annotation.meta;
public enum When { ALWAYS, UNKNOWN, MAYBE, NEVER }
// FILE: javax/annotation/meta/TypeQualifier.java
package javax.annotation.meta;
import java.lang.annotation.*;
@Documented @Target(ElementType.ANNOTATION_TYPE) @Retention(RetentionPolicy.RUNTIME)
public @interface TypeQualifier { Class<?> applicableTo() default Object.class; }
// FILE: javax/annotation/meta/TypeQualifierNickname.java
package javax.annotation.meta;
import java.lang.annotation.*;
@Documented @Target(ElementType.ANNOTATION_TYPE)
public @interface TypeQualifierNickname {}
// FILE: javax/annotation/Nonnull.java
package javax.annotation;
import java.lang.annotation.*;
import javax.annotation.meta.*;
@Documented @TypeQualifier @Retention(RetentionPolicy.RUNTIME)
public @interface Nonnull { When when() default When.ALWAYS; }
// FILE: spr/Nullable.java
package spr;
import java.lang.annotation.*;
import javax.annotation.Nonnull;
import javax.annotation.meta.*;
@Target({ElementType.TYPE_USE}) @Retention(RetentionPolicy.RUNTIME) @Nonnull(when = When.MAYBE) @TypeQualifierNickname
public @interface Nullable {}
// FILE: spr/NotNull.java
package spr;
import java.lang.annotation.*;
import javax.annotation.Nonnull;
import javax.annotation.meta.*;
@Target({ElementType.METHOD, ElementType.PARAMETER}) @Retention(RetentionPolicy.RUNTIME) @Nonnull @TypeQualifierNickname
public @interface NotNull {}
// FILE: J1.java
import spr.*;
public interface J1<T> { T @Nullable [] getFoo(); }
// FILE: J2.java
import spr.*;
public class J2 implements J1<String> { @NotNull public String[] getFoo() { return null; } }
// FILE: NotNull.kt
package spr
import javax.annotation.meta.TypeQualifierNickname
import javax.annotation.Nonnull
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Nonnull
@TypeQualifierNickname
annotation class NotNull
// FILE: main.kt
fun bar(j2: J2) {
    j2.foo.get(0)
}
