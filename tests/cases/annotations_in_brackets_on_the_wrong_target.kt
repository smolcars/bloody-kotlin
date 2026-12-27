// REJECT: this annotation is not applicable to target
// Annotations for the file, but in brackets on a class.
annotation class First
annotation class Second

@file:[First Second]
@[First Second]
class Marked(@param:[First Second] val both: Int, @[First] @Second val one: Int)
