// NAMES: -Xname-based-destructuring=only-syntax
// ONLY OURS: Main.kt:5:6: warning: WRAPPED_LHS_IN_ASSIGNMENT_WARNING
@Target(AnnotationTarget.LOCAL_VARIABLE)
annotation class Ann
data class Person(val fullName: String)
fun annSimpleNegative(person: Person) {
    (@Ann val fullName) = person
}
