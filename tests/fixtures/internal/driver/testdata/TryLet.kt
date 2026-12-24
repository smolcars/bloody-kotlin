data class Page(val title: String)
fun title(old: Page?, replacement: String?, fail: Boolean): String {
    var page: Page? = old
    if (page == null) {
        page = Page("first")
        try {
            replacement?.let {
                page = page.copy(title = it)
                if (fail) error("changed")
            }
        } catch (e: Exception) {}
    }
    return page.title
}
fun main() {
    check(title(null, "next", true) == "next")
    check(title(null, null, false) == "first")
    check(title(Page("last"), "next", true) == "last")
}
