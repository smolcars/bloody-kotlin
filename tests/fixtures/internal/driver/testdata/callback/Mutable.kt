class Screen(private var text: String?) {
    fun listener(): Runnable? {
        if (text == null) return null
        return object : Runnable {
            override fun run() { use(text) } // ERROR type mismatch
        }
    }
    fun use(text: String) {}
}
