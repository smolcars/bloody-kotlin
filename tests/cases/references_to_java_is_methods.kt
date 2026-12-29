// A reference to a method isX() of a Java class is one to a function, though the class seems to have a property isX.
import java.io.File
import kotlin.reflect.*
open class K { val isOpen = true; val open = 1; fun getX() = 2 }
enum class E { A }
fun main() {
  println((K::isOpen as Any).javaClass.superclass)
  println((K()::isOpen as Any).javaClass.superclass)
  println((File("/")::isHidden as Any).javaClass.superclass)
  println((Throwable::message as Any).javaClass.superclass)
  println((Thread.currentThread()::isDaemon as Any).javaClass.superclass)
  val l: KCallable<Boolean> = File::isHidden
  println((l as Any).javaClass.superclass)
  val m: (File) -> Boolean = File::isHidden
  println(m(File("/")))
  println((List<Int>::isEmpty as Any).javaClass.superclass)
  println((String::isEmpty as Any).javaClass.superclass)
  println((java.util.ArrayList<Int>::isEmpty as Any).javaClass.superclass)
  with(File("/")) { println((::isHidden as Any).javaClass.superclass) }
  println(File::isHidden.name)
  println(listOf(File("/")).map(File::isHidden))
}
