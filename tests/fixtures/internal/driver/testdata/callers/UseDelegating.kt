import lib.*
fun main() {
    check(Factory.create() == "OK")
    check(Factory.create(second = "!") == "O!")
}
