import store.Store
fun consume(store: Store) = store.backend() // ERROR cannot access class 'db.Backend'
