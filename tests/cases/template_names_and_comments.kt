// A name in backticks and a comment inside ${} may hold quotes and braces.
val `it's` = 1
val `a"b` = 2
val `c$d` = 3
val `e{f}` = 4
val `g{` = 5
val `h}` = 6
val String.`q's`: Int get() = length

fun main() {
    println("${`it's`} ${`it's`.toString(16)} ${`it's` + `a"b`} $`it's`")
    println("${`a"b`} ${`c$d`} ${`e{f}`} ${`g{`} ${`h}`} $`a"b` $`h}`")
    println("""${`it's`} ${`a"b`} ${`g{`} ${`h}`} ${`c$d`}""")
    println("${"abc".`q's`} ${"${`it's`}"} ${run { `h}` }}")
    val x = 5
    println("${x /* " } */ } ${x /* it's { */ + 1} ${x /* a /* } */ " */ + 2} ${x / 2}")
    println("${x // it's }
    } b")
    println("""${x /* " } */ } ${x // }
    }""")
}
