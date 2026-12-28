// REJECT: overrides nothing
// The override in between takes a String that isn't null, and hides ClassLoader's, although it has another return type.
open class Middle : ClassLoader() {
    override fun getClassLoadingLock(className: String): String = className
}

class Low : Middle() {
    override fun getClassLoadingLock(className: String?): String = ""
}
