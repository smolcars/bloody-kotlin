package app

import androidx.compose.runtime.Composable

interface Counter {
    val count: Int
        @Composable get
}

class DelegatedCounter(counter: Counter) : Counter by counter
