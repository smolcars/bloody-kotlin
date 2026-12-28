package lib
inline fun invokeOnce(x:Int,block:(Int)->Int):Int {
    val v=x*2
    return block(v)
}
inline fun invokeOuter(x:Int,block:(Int)->Int):Int {
    return invokeOnce(x){n->block(n+1)}
}
inline fun invokeThird(x:Int,block:(Int)->Int):Int {
    return invokeOuter(x){m->block(m+2)}
}
