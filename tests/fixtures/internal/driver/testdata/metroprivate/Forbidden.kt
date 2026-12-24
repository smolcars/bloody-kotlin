import fixtures.*
fun bypass(w: Widget, value: Engine) {
    w.engine = value // ERROR cannot access 'engine': it is private in 'Base'
}
