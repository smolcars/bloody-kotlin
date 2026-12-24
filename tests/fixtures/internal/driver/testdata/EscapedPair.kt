fun main() {
    val s = "x\uD834\uDD65!"
    check(s.length == 4)
    check(s[1].code == 0xD834 && s[2].code == 0xDD65)
    check(s == "x𝅥!")
    check("\uD83D\uDE03\uD83D\uDE01" == "😃😁")
    check("\\uD83D\\uDE03" == """\uD83D\uDE03""")
}
