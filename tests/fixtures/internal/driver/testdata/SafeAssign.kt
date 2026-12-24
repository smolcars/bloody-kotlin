class Child { var title = "" }
class Parent(val child: Child?, val name: String)
fun copy(p: Parent?) { p?.child?.title = p.name }
fun main() {
    copy(null)
    copy(Parent(null, "unused"))
    val child = Child()
    copy(Parent(child, "ok"))
    check(child.title == "ok")
}
