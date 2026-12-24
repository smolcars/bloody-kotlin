package app

fun leak(value: Record): Any = Base.Meta(value.label) // ERROR cannot access 'Base.Meta'
