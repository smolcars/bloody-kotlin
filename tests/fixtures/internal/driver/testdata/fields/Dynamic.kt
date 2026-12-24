fun bad(e: String?): Int = when (e?.trim()) {
    Platform.DYNAMIC -> e.length
    else -> 0
}
