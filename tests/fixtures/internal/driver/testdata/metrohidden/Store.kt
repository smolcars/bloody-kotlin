package store
import db.Backend
import dev.zacsweers.metro.*
@ContributesTo(AppScope::class)
interface Store {
    @Provides @SingleIn(AppScope::class) fun backend(): Backend = Backend(6)
    @Provides fun size(backend: Backend): Int = backend.id
}
