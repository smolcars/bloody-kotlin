sealed interface Store {
    class Disk(val path: () -> String) : Store
    companion object
}
fun Store.Companion.Disk(dir: String, file: String) = Store.Disk { dir + "/" + file }
fun Store.Companion.Disk(path: String) = Store.Disk { path }
fun main() {
    check(Store.Disk("home", "db").path() == "home/db")
    check(Store.Disk("file").path() == "file")
    check(Store.Disk { "local" }.path() == "local")
}
