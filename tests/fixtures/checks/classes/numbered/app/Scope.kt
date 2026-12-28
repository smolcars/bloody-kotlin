import lib.invokeOuter
fun call(x:Int) = invokeOuter(x){i->
    val y=i+1
    y
}
fun nested(x:Int) = lib.invokeThird(x){i->i+1}
