// A companion object uses its properties through their accessors, also those whose fields the outer class has, so that a mock of it
// can answer. For the private fields it uses the outer class's own accessors.
class Manager {
    companion object {
        @JvmStatic
        var existing: Manager? = null
            private set

        var count = 0

        private var hidden = 0

        fun viaGetter(): Manager? = existing

        fun viaSetter() {
            count = count + 1
        }

        fun direct() {
            existing = Manager()
            hidden = hidden + 1
        }
    }
}
