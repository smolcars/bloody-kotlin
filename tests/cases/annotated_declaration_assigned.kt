// NAMES: -Xname-based-destructuring=only-syntax
// OTHER COLUMNS: Main.kt:5:6
@Target(AnnotationTarget.LOCAL_VARIABLE)
annotation class Ann
data class Person(val fullName: String)
fun annSimpleNegative(person: Person) {
    (@Ann val fullName) = person
}
