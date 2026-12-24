package wiring
class Setting(val key: String)
fun Setting(file: java.io.File) = Setting(file.name)
