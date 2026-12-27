// MESSAGES:
// The annotation covers its type only, also when the name has characters of several bytes.
class `漢漢漢漢漢`
class Box<A, B>

fun f(x: Box<@Suppress("REDUNDANT_NULLABLE") `漢漢漢漢漢`, Int??>) {}

fun g(x: Box<@Suppress("REDUNDANT_NULLABLE") `漢漢漢漢漢`??, Int??>) {}
