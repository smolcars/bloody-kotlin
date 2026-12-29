// NAMES: -Xname-based-destructuring=only-syntax
@Target(AnnotationTarget.LOCAL_VARIABLE)
annotation class Ann
data class Person(val fullName: String)
fun annSimpleNegative(person: Person) {
    (@Ann val fullName) = person
}
