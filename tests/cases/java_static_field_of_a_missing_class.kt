// REJECT: cannot access class 'hidden.Missing'
// A field whose class isn't there can't be used, also if the class has type arguments.
val field = Fields.FIELD

// FILE: lib/hidden/Hidden.kt
package hidden

class Hidden

// FILE: lib/hidden/Missing.java
package hidden;

public class Missing<T> {}

// FILE: lib/Fields.java
public class Fields {
    public static final hidden.Missing<String> FIELD = null;
}
