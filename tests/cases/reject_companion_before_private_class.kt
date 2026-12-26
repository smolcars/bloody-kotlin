// REJECT: class 'Ad.Upd' is not abstract and does not implement abstract member 'msg'
interface Multi { val msg: String }

class Ad {
  companion object
  private class Upd : Vh()
  private abstract class Vh : Multi { private val other = "" }
}

fun main() {}
