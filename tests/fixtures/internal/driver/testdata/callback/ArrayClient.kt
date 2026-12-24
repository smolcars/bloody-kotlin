class Client : Base()
fun main() {
    val sink: Sink = Client()
    check(sink.send(arrayOf("name")) == "name")
}
