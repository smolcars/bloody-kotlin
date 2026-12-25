import A.Companion.newInstance
import B.Companion.newInstance
import C.Companion.newInstance
class A { companion object { fun newInstance() = A() } }
class B { companion object { fun newInstance(s: String, p: Boolean) = B() } }
class C { companion object { fun newInstance(isFeed: Boolean, blogId: Long, postId: Long) = C(); fun newInstance(blogId: Long, postId: Long) = "two" } }
fun main() { println(newInstance("a", true)::class.java.name); println(newInstance()::class.java.name); println(newInstance(isFeed = true, blogId = 1, postId = 2)::class.java.name); println(newInstance(1, 2)) }
