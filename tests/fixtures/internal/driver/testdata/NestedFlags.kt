package options

class Options {
    @Retention(AnnotationRetention.SOURCE)
    annotation class State {
        companion object {
            const val READY = 3
        }
    }
}
