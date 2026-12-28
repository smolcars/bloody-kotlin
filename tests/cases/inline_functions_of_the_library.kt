// Calls the inline functions of the library with lambdas, those of collections on several kinds of them.
@file:OptIn(ExperimentalStdlibApi::class, ExperimentalUnsignedTypes::class)
@file:Suppress("DEPRECATION")

fun n(x: Any): Int = when (x) {
    is Int -> x
    is UInt -> x.toInt()
    is String -> x.length
    else -> (x as Char) - '`'
}

fun text(x: Any?): String = when (x) {
    is IntArray -> x.toList().toString()
    is Array<*> -> x.toList().toString()
    is Sequence<*> -> x.toList().toString()
    else -> x.toString()
}

fun show(name: String, results: List<Any?>) {
    println("$name: ${results.joinToString("; ") { text(it) }}")
}

fun iterable(xs: Iterable<Int>, others: Iterable<Int>) {
    show("iterable", listOf(
        xs.associateBy { n(it) }, xs.associateBy({ n(it) }, { "$it" }), xs.associateByTo(HashMap()) { n(it) }, xs.associate { n(it) to "$it" },
        xs.associateTo(HashMap()) { n(it) to "$it" }, xs.associateWith { n(it) }, xs.associateWithTo(HashMap()) { n(it) }, xs.all { n(it) > 0 },
        xs.any { n(it) > 2 }, xs.none { n(it) > 2 }, xs.count { n(it) > 1 }, xs.distinctBy { n(it) }, xs.dropWhile { n(it) < 2 }, xs.takeWhile { n(it) < 2 },
        xs.filter { n(it) > 1 }, xs.filterTo(ArrayList()) { n(it) > 1 }, xs.filterNot { n(it) > 1 }, xs.filterNotTo(ArrayList()) { n(it) > 1 },
        xs.filterIndexed { i, x -> i + n(x) > 2 }, xs.filterIndexedTo(ArrayList()) { i, x -> i + n(x) > 2 }, xs.find { n(it) > 1 }, xs.findLast { n(it) > 1 },
        xs.first { n(it) > 1 }, xs.firstOrNull { n(it) > 9 }, xs.firstNotNullOf { x -> n(x).takeIf { it > 1 } },
        xs.firstNotNullOfOrNull { x -> n(x).takeIf { it > 9 } }, xs.last { n(it) > 1 }, xs.lastOrNull { n(it) > 9 }, xs.single { n(it) == 3 },
        xs.singleOrNull { n(it) > 0 }, xs.flatMap { listOf(n(it), 0) }, xs.flatMapTo(ArrayList()) { listOf(n(it), 0) }, xs.flatMap { sequenceOf(n(it), 0) },
        xs.flatMapTo(ArrayList()) { sequenceOf(n(it), 0) }, xs.flatMapIndexed { i, x -> listOf(i, n(x)) },
        xs.flatMapIndexedTo(ArrayList()) { i, x -> listOf(i, n(x)) }, xs.fold(1) { a, x -> a * 3 + n(x) }, xs.foldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.groupBy { n(it) % 2 }, xs.groupBy({ n(it) % 2 }, { "$it" }), xs.groupByTo(HashMap()) { n(it) % 2 }, xs.groupByTo(HashMap(), { n(it) % 2 }, { "$it" }),
        xs.indexOfFirst { n(it) > 1 }, xs.indexOfLast { n(it) > 1 }, xs.map { n(it) }, xs.mapTo(ArrayList()) { n(it) }, xs.mapIndexed { i, x -> i * n(x) },
        xs.mapIndexedTo(ArrayList()) { i, x -> i * n(x) }, xs.mapNotNull { x -> n(x).takeIf { it > 1 } },
        xs.mapNotNullTo(ArrayList()) { x -> n(x).takeIf { it > 1 } }, xs.mapIndexedNotNull { i, x -> n(x).takeIf { it > i } },
        xs.mapIndexedNotNullTo(ArrayList()) { i, x -> n(x).takeIf { it > i } }, xs.maxBy { n(it) }, xs.maxByOrNull { -n(it) }, xs.maxOf { n(it) },
        xs.maxOf { n(it) * 0.5 }, xs.maxOf { n(it) * 0.5f }, xs.maxOfOrNull { n(it) }, xs.maxOfWith(reverseOrder()) { n(it) },
        xs.maxOfWithOrNull(reverseOrder()) { n(it) }, xs.minBy { n(it) }, xs.minByOrNull { -n(it) }, xs.minOf { n(it) }, xs.minOf { n(it) * 0.5 },
        xs.minOf { n(it) * 0.5f }, xs.minOfOrNull { n(it) }, xs.minOfWith(reverseOrder()) { n(it) }, xs.minOfWithOrNull(reverseOrder()) { n(it) },
        xs.onEach { n(it) }.toList(), xs.onEachIndexed { i, x -> i + n(x) }.toList(), xs.partition { n(it) > 1 }, xs.reduce { a, x -> if (n(x) > 1) x else a },
        xs.reduceIndexed { i, a, x -> if (i > 1) x else a }, xs.reduceIndexedOrNull { i, a, x -> if (i > 1) x else a },
        xs.reduceOrNull { a, x -> if (n(x) > 1) x else a }, xs.runningFold(1) { a, x -> a + n(x) }, xs.runningFoldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.runningReduce { a, x -> if (n(x) > 1) x else a }, xs.runningReduceIndexed { i, a, x -> if (i > 1) x else a }, xs.scan(1) { a, x -> a + n(x) },
        xs.scanIndexed(1) { i, a, x -> a * i + n(x) }, xs.sortedBy { -n(it) }, xs.sortedByDescending { n(it) }, xs.sumBy { n(it) }, xs.sumByDouble { n(it) * 0.5 },
        xs.sumOf { n(it) }, xs.sumOf { n(it) * 0.5 }, xs.sumOf { n(it).toLong() }, xs.sumOf { n(it).toUInt() }, xs.zip(others) { a, b -> n(a) * n(b) },
        xs.zipWithNext { a, b -> n(a) - n(b) }, xs.groupingBy { n(it) % 2 }.aggregate { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.aggregateTo(HashMap()) { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.fold(1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.fold({ k, _ -> k }) { _, a, x -> a + n(x) },
        xs.groupingBy { n(it) % 2 }.foldTo(HashMap(), 1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.reduce { _, a, x -> if (n(x) > 1) x else a },
        xs.groupingBy { n(it) % 2 }.reduceTo(HashMap()) { _, a, x -> if (n(x) > 1) x else a }, xs.allDistinctBy { n(it) }, xs.allEqualBy { n(it) },
        xs.isSortedBy { n(it) }, xs.isSortedByDescending { n(it) },
    ))
    xs.forEach { print("${n(it)} ") }
    xs.forEachIndexed { i, x -> print("$i ${n(x)} ") }
    println()
}

fun list(xs: List<String>, others: List<String>) {
    show("list", listOf(
        xs.associateBy { n(it) }, xs.associateBy({ n(it) }, { "$it" }), xs.associateByTo(HashMap()) { n(it) }, xs.associate { n(it) to "$it" },
        xs.associateTo(HashMap()) { n(it) to "$it" }, xs.associateWith { n(it) }, xs.associateWithTo(HashMap()) { n(it) }, xs.all { n(it) > 0 },
        xs.any { n(it) > 2 }, xs.none { n(it) > 2 }, xs.count { n(it) > 1 }, xs.distinctBy { n(it) }, xs.dropWhile { n(it) < 2 }, xs.dropLastWhile { n(it) > 1 },
        xs.takeWhile { n(it) < 2 }, xs.takeLastWhile { n(it) > 1 }, xs.filter { n(it) > 1 }, xs.filterTo(ArrayList()) { n(it) > 1 }, xs.filterNot { n(it) > 1 },
        xs.filterNotTo(ArrayList()) { n(it) > 1 }, xs.filterIndexed { i, x -> i + n(x) > 2 }, xs.filterIndexedTo(ArrayList()) { i, x -> i + n(x) > 2 },
        xs.find { n(it) > 1 }, xs.findLast { n(it) > 1 }, xs.first { n(it) > 1 }, xs.firstOrNull { n(it) > 9 }, xs.firstNotNullOf { x -> n(x).takeIf { it > 1 } },
        xs.firstNotNullOfOrNull { x -> n(x).takeIf { it > 9 } }, xs.last { n(it) > 1 }, xs.lastOrNull { n(it) > 9 }, xs.single { n(it) == 3 },
        xs.singleOrNull { n(it) > 0 }, xs.flatMap { listOf(n(it), 0) }, xs.flatMapTo(ArrayList()) { listOf(n(it), 0) }, xs.flatMap { sequenceOf(n(it), 0) },
        xs.flatMapTo(ArrayList()) { sequenceOf(n(it), 0) }, xs.flatMapIndexed { i, x -> listOf(i, n(x)) },
        xs.flatMapIndexedTo(ArrayList()) { i, x -> listOf(i, n(x)) }, xs.fold(1) { a, x -> a * 3 + n(x) }, xs.foldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.foldRight(1) { x, a -> a * 3 + n(x) }, xs.foldRightIndexed(1) { i, x, a -> a * i + n(x) }, xs.groupBy { n(it) % 2 }, xs.groupBy({ n(it) % 2 }, { "$it" }),
        xs.groupByTo(HashMap()) { n(it) % 2 }, xs.groupByTo(HashMap(), { n(it) % 2 }, { "$it" }), xs.indexOfFirst { n(it) > 1 }, xs.indexOfLast { n(it) > 1 },
        xs.map { n(it) }, xs.mapTo(ArrayList()) { n(it) }, xs.mapIndexed { i, x -> i * n(x) }, xs.mapIndexedTo(ArrayList()) { i, x -> i * n(x) },
        xs.mapNotNull { x -> n(x).takeIf { it > 1 } }, xs.mapNotNullTo(ArrayList()) { x -> n(x).takeIf { it > 1 } },
        xs.mapIndexedNotNull { i, x -> n(x).takeIf { it > i } }, xs.mapIndexedNotNullTo(ArrayList()) { i, x -> n(x).takeIf { it > i } }, xs.maxBy { n(it) },
        xs.maxByOrNull { -n(it) }, xs.maxOf { n(it) }, xs.maxOf { n(it) * 0.5 }, xs.maxOf { n(it) * 0.5f }, xs.maxOfOrNull { n(it) },
        xs.maxOfWith(reverseOrder()) { n(it) }, xs.maxOfWithOrNull(reverseOrder()) { n(it) }, xs.minBy { n(it) }, xs.minByOrNull { -n(it) }, xs.minOf { n(it) },
        xs.minOf { n(it) * 0.5 }, xs.minOf { n(it) * 0.5f }, xs.minOfOrNull { n(it) }, xs.minOfWith(reverseOrder()) { n(it) },
        xs.minOfWithOrNull(reverseOrder()) { n(it) }, xs.onEach { n(it) }.toList(), xs.onEachIndexed { i, x -> i + n(x) }.toList(), xs.partition { n(it) > 1 },
        xs.reduce { a, x -> if (n(x) > 1) x else a }, xs.reduceIndexed { i, a, x -> if (i > 1) x else a }, xs.reduceIndexedOrNull { i, a, x -> if (i > 1) x else a },
        xs.reduceOrNull { a, x -> if (n(x) > 1) x else a }, xs.reduceRight { x, a -> if (n(x) > 1) x else a },
        xs.reduceRightIndexed { i, x, a -> if (i > 1) x else a }, xs.reduceRightIndexedOrNull { i, x, a -> if (i > 1) x else a },
        xs.reduceRightOrNull { x, a -> if (n(x) > 1) x else a }, xs.runningFold(1) { a, x -> a + n(x) }, xs.runningFoldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.runningReduce { a, x -> if (n(x) > 1) x else a }, xs.runningReduceIndexed { i, a, x -> if (i > 1) x else a }, xs.scan(1) { a, x -> a + n(x) },
        xs.scanIndexed(1) { i, a, x -> a * i + n(x) }, xs.sortedBy { -n(it) }, xs.sortedByDescending { n(it) }, xs.sumBy { n(it) }, xs.sumByDouble { n(it) * 0.5 },
        xs.sumOf { n(it) }, xs.sumOf { n(it) * 0.5 }, xs.sumOf { n(it).toLong() }, xs.sumOf { n(it).toUInt() }, xs.zip(others) { a, b -> n(a) * n(b) },
        xs.zipWithNext { a, b -> n(a) - n(b) }, xs.groupingBy { n(it) % 2 }.aggregate { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.aggregateTo(HashMap()) { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.fold(1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.fold({ k, _ -> k }) { _, a, x -> a + n(x) },
        xs.groupingBy { n(it) % 2 }.foldTo(HashMap(), 1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.reduce { _, a, x -> if (n(x) > 1) x else a },
        xs.groupingBy { n(it) % 2 }.reduceTo(HashMap()) { _, a, x -> if (n(x) > 1) x else a }, xs.allDistinctBy { n(it) }, xs.allEqualBy { n(it) },
        xs.isSortedBy { n(it) }, xs.isSortedByDescending { n(it) },
    ))
    xs.forEach { print("${n(it)} ") }
    xs.forEachIndexed { i, x -> print("$i ${n(x)} ") }
    println()
}

fun sequence(xs: Sequence<Int>, others: Sequence<Int>) {
    show("sequence", listOf(
        xs.associateBy { n(it) }, xs.associateBy({ n(it) }, { "$it" }), xs.associateByTo(HashMap()) { n(it) }, xs.associate { n(it) to "$it" },
        xs.associateTo(HashMap()) { n(it) to "$it" }, xs.associateWith { n(it) }, xs.associateWithTo(HashMap()) { n(it) }, xs.all { n(it) > 0 },
        xs.any { n(it) > 2 }, xs.none { n(it) > 2 }, xs.count { n(it) > 1 }, xs.distinctBy { n(it) }, xs.dropWhile { n(it) < 2 }, xs.takeWhile { n(it) < 2 },
        xs.filter { n(it) > 1 }, xs.filterTo(ArrayList()) { n(it) > 1 }, xs.filterNot { n(it) > 1 }, xs.filterNotTo(ArrayList()) { n(it) > 1 },
        xs.filterIndexed { i, x -> i + n(x) > 2 }, xs.filterIndexedTo(ArrayList()) { i, x -> i + n(x) > 2 }, xs.find { n(it) > 1 }, xs.findLast { n(it) > 1 },
        xs.first { n(it) > 1 }, xs.firstOrNull { n(it) > 9 }, xs.firstNotNullOf { x -> n(x).takeIf { it > 1 } },
        xs.firstNotNullOfOrNull { x -> n(x).takeIf { it > 9 } }, xs.last { n(it) > 1 }, xs.lastOrNull { n(it) > 9 }, xs.single { n(it) == 3 },
        xs.singleOrNull { n(it) > 0 }, xs.flatMap { listOf(n(it), 0) }, xs.flatMapTo(ArrayList()) { listOf(n(it), 0) }, xs.flatMap { sequenceOf(n(it), 0) },
        xs.flatMapTo(ArrayList()) { sequenceOf(n(it), 0) }, xs.flatMapIndexed { i, x -> listOf(i, n(x)) },
        xs.flatMapIndexedTo(ArrayList()) { i, x -> listOf(i, n(x)) }, xs.fold(1) { a, x -> a * 3 + n(x) }, xs.foldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.groupBy { n(it) % 2 }, xs.groupBy({ n(it) % 2 }, { "$it" }), xs.groupByTo(HashMap()) { n(it) % 2 }, xs.groupByTo(HashMap(), { n(it) % 2 }, { "$it" }),
        xs.indexOfFirst { n(it) > 1 }, xs.indexOfLast { n(it) > 1 }, xs.map { n(it) }, xs.mapTo(ArrayList()) { n(it) }, xs.mapIndexed { i, x -> i * n(x) },
        xs.mapIndexedTo(ArrayList()) { i, x -> i * n(x) }, xs.mapNotNull { x -> n(x).takeIf { it > 1 } },
        xs.mapNotNullTo(ArrayList()) { x -> n(x).takeIf { it > 1 } }, xs.mapIndexedNotNull { i, x -> n(x).takeIf { it > i } },
        xs.mapIndexedNotNullTo(ArrayList()) { i, x -> n(x).takeIf { it > i } }, xs.maxBy { n(it) }, xs.maxByOrNull { -n(it) }, xs.maxOf { n(it) },
        xs.maxOf { n(it) * 0.5 }, xs.maxOf { n(it) * 0.5f }, xs.maxOfOrNull { n(it) }, xs.maxOfWith(reverseOrder()) { n(it) },
        xs.maxOfWithOrNull(reverseOrder()) { n(it) }, xs.minBy { n(it) }, xs.minByOrNull { -n(it) }, xs.minOf { n(it) }, xs.minOf { n(it) * 0.5 },
        xs.minOf { n(it) * 0.5f }, xs.minOfOrNull { n(it) }, xs.minOfWith(reverseOrder()) { n(it) }, xs.minOfWithOrNull(reverseOrder()) { n(it) },
        xs.onEach { n(it) }.toList(), xs.onEachIndexed { i, x -> i + n(x) }.toList(), xs.partition { n(it) > 1 }, xs.reduce { a, x -> if (n(x) > 1) x else a },
        xs.reduceIndexed { i, a, x -> if (i > 1) x else a }, xs.reduceIndexedOrNull { i, a, x -> if (i > 1) x else a },
        xs.reduceOrNull { a, x -> if (n(x) > 1) x else a }, xs.runningFold(1) { a, x -> a + n(x) }, xs.runningFoldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.runningReduce { a, x -> if (n(x) > 1) x else a }, xs.runningReduceIndexed { i, a, x -> if (i > 1) x else a }, xs.scan(1) { a, x -> a + n(x) },
        xs.scanIndexed(1) { i, a, x -> a * i + n(x) }, xs.sortedBy { -n(it) }, xs.sortedByDescending { n(it) }, xs.sumBy { n(it) }, xs.sumByDouble { n(it) * 0.5 },
        xs.sumOf { n(it) }, xs.sumOf { n(it) * 0.5 }, xs.sumOf { n(it).toLong() }, xs.sumOf { n(it).toUInt() }, xs.zip(others) { a, b -> n(a) * n(b) },
        xs.zipWithNext { a, b -> n(a) - n(b) }, xs.groupingBy { n(it) % 2 }.aggregate { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.aggregateTo(HashMap()) { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.fold(1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.fold({ k, _ -> k }) { _, a, x -> a + n(x) },
        xs.groupingBy { n(it) % 2 }.foldTo(HashMap(), 1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.reduce { _, a, x -> if (n(x) > 1) x else a },
        xs.groupingBy { n(it) % 2 }.reduceTo(HashMap()) { _, a, x -> if (n(x) > 1) x else a }, xs.allDistinctBy { n(it) }, xs.allEqualBy { n(it) },
        xs.isSortedBy { n(it) }, xs.isSortedByDescending { n(it) },
    ))
    xs.forEach { print("${n(it)} ") }
    xs.forEachIndexed { i, x -> print("$i ${n(x)} ") }
    println()
}

fun chars(xs: CharSequence, others: CharSequence) {
    show("chars", listOf(
        xs.associateBy { n(it) }, xs.associateBy({ n(it) }, { "$it" }), xs.associateByTo(HashMap()) { n(it) }, xs.associate { n(it) to "$it" },
        xs.associateTo(HashMap()) { n(it) to "$it" }, xs.associateWith { n(it) }, xs.associateWithTo(HashMap()) { n(it) }, xs.all { n(it) > 0 },
        xs.any { n(it) > 2 }, xs.none { n(it) > 2 }, xs.count { n(it) > 1 }, xs.dropWhile { n(it) < 2 }, xs.dropLastWhile { n(it) > 1 }, xs.takeWhile { n(it) < 2 },
        xs.takeLastWhile { n(it) > 1 }, xs.filter { n(it) > 1 }, xs.filterNot { n(it) > 1 }, xs.filterIndexed { i, x -> i + n(x) > 2 }, xs.find { n(it) > 1 },
        xs.findLast { n(it) > 1 }, xs.first { n(it) > 1 }, xs.firstOrNull { n(it) > 9 }, xs.firstNotNullOf { x -> n(x).takeIf { it > 1 } },
        xs.firstNotNullOfOrNull { x -> n(x).takeIf { it > 9 } }, xs.last { n(it) > 1 }, xs.lastOrNull { n(it) > 9 }, xs.single { n(it) == 3 },
        xs.singleOrNull { n(it) > 0 }, xs.flatMap { listOf(n(it), 0) }, xs.flatMapTo(ArrayList()) { listOf(n(it), 0) },
        xs.flatMapIndexed { i, x -> listOf(i, n(x)) }, xs.flatMapIndexedTo(ArrayList()) { i, x -> listOf(i, n(x)) }, xs.fold(1) { a, x -> a * 3 + n(x) },
        xs.foldIndexed(1) { i, a, x -> a * i + n(x) }, xs.foldRight(1) { x, a -> a * 3 + n(x) }, xs.foldRightIndexed(1) { i, x, a -> a * i + n(x) },
        xs.groupBy { n(it) % 2 }, xs.groupBy({ n(it) % 2 }, { "$it" }), xs.groupByTo(HashMap()) { n(it) % 2 }, xs.groupByTo(HashMap(), { n(it) % 2 }, { "$it" }),
        xs.indexOfFirst { n(it) > 1 }, xs.indexOfLast { n(it) > 1 }, xs.map { n(it) }, xs.mapTo(ArrayList()) { n(it) }, xs.mapIndexed { i, x -> i * n(x) },
        xs.mapIndexedTo(ArrayList()) { i, x -> i * n(x) }, xs.mapNotNull { x -> n(x).takeIf { it > 1 } },
        xs.mapNotNullTo(ArrayList()) { x -> n(x).takeIf { it > 1 } }, xs.mapIndexedNotNull { i, x -> n(x).takeIf { it > i } },
        xs.mapIndexedNotNullTo(ArrayList()) { i, x -> n(x).takeIf { it > i } }, xs.maxBy { n(it) }, xs.maxByOrNull { -n(it) }, xs.maxOf { n(it) },
        xs.maxOf { n(it) * 0.5 }, xs.maxOf { n(it) * 0.5f }, xs.maxOfOrNull { n(it) }, xs.maxOfWith(reverseOrder()) { n(it) },
        xs.maxOfWithOrNull(reverseOrder()) { n(it) }, xs.minBy { n(it) }, xs.minByOrNull { -n(it) }, xs.minOf { n(it) }, xs.minOf { n(it) * 0.5 },
        xs.minOf { n(it) * 0.5f }, xs.minOfOrNull { n(it) }, xs.minOfWith(reverseOrder()) { n(it) }, xs.minOfWithOrNull(reverseOrder()) { n(it) },
        xs.onEach { n(it) }.toList(), xs.onEachIndexed { i, x -> i + n(x) }.toList(), xs.partition { n(it) > 1 }, xs.reduce { a, x -> if (n(x) > 1) x else a },
        xs.reduceIndexed { i, a, x -> if (i > 1) x else a }, xs.reduceIndexedOrNull { i, a, x -> if (i > 1) x else a },
        xs.reduceOrNull { a, x -> if (n(x) > 1) x else a }, xs.reduceRight { x, a -> if (n(x) > 1) x else a },
        xs.reduceRightIndexed { i, x, a -> if (i > 1) x else a }, xs.reduceRightIndexedOrNull { i, x, a -> if (i > 1) x else a },
        xs.reduceRightOrNull { x, a -> if (n(x) > 1) x else a }, xs.runningFold(1) { a, x -> a + n(x) }, xs.runningFoldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.runningReduce { a, x -> if (n(x) > 1) x else a }, xs.runningReduceIndexed { i, a, x -> if (i > 1) x else a }, xs.scan(1) { a, x -> a + n(x) },
        xs.scanIndexed(1) { i, a, x -> a * i + n(x) }, xs.sumBy { n(it) }, xs.sumByDouble { n(it) * 0.5 }, xs.sumOf { n(it) }, xs.sumOf { n(it) * 0.5 },
        xs.sumOf { n(it).toLong() }, xs.sumOf { n(it).toUInt() }, xs.zip(others) { a, b -> n(a) * n(b) }, xs.zipWithNext { a, b -> n(a) - n(b) },
        xs.trim { n(it) == 3 }, xs.trimStart { n(it) == 3 }, xs.trimEnd { n(it) == 1 },
        xs.groupingBy { n(it) % 2 }.aggregate { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.aggregateTo(HashMap()) { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.fold(1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.fold({ k, _ -> k }) { _, a, x -> a + n(x) },
        xs.groupingBy { n(it) % 2 }.foldTo(HashMap(), 1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.reduce { _, a, x -> if (n(x) > 1) x else a },
        xs.groupingBy { n(it) % 2 }.reduceTo(HashMap()) { _, a, x -> if (n(x) > 1) x else a },
    ))
    xs.forEach { print("${n(it)} ") }
    xs.forEachIndexed { i, x -> print("$i ${n(x)} ") }
    println()
}

fun ints(xs: IntArray, others: IntArray) {
    show("ints", listOf(
        xs.associateBy { n(it) }, xs.associateBy({ n(it) }, { "$it" }), xs.associateByTo(HashMap()) { n(it) }, xs.associate { n(it) to "$it" },
        xs.associateTo(HashMap()) { n(it) to "$it" }, xs.associateWith { n(it) }, xs.associateWithTo(HashMap()) { n(it) }, xs.all { n(it) > 0 },
        xs.any { n(it) > 2 }, xs.none { n(it) > 2 }, xs.count { n(it) > 1 }, xs.distinctBy { n(it) }, xs.dropWhile { n(it) < 2 }, xs.dropLastWhile { n(it) > 1 },
        xs.takeWhile { n(it) < 2 }, xs.takeLastWhile { n(it) > 1 }, xs.filter { n(it) > 1 }, xs.filterTo(ArrayList()) { n(it) > 1 }, xs.filterNot { n(it) > 1 },
        xs.filterNotTo(ArrayList()) { n(it) > 1 }, xs.filterIndexed { i, x -> i + n(x) > 2 }, xs.filterIndexedTo(ArrayList()) { i, x -> i + n(x) > 2 },
        xs.find { n(it) > 1 }, xs.findLast { n(it) > 1 }, xs.first { n(it) > 1 }, xs.firstOrNull { n(it) > 9 }, xs.last { n(it) > 1 }, xs.lastOrNull { n(it) > 9 },
        xs.single { n(it) == 3 }, xs.singleOrNull { n(it) > 0 }, xs.flatMap { listOf(n(it), 0) }, xs.flatMapTo(ArrayList()) { listOf(n(it), 0) },
        xs.flatMapIndexed { i, x -> listOf(i, n(x)) }, xs.flatMapIndexedTo(ArrayList()) { i, x -> listOf(i, n(x)) }, xs.fold(1) { a, x -> a * 3 + n(x) },
        xs.foldIndexed(1) { i, a, x -> a * i + n(x) }, xs.foldRight(1) { x, a -> a * 3 + n(x) }, xs.foldRightIndexed(1) { i, x, a -> a * i + n(x) },
        xs.groupBy { n(it) % 2 }, xs.groupBy({ n(it) % 2 }, { "$it" }), xs.groupByTo(HashMap()) { n(it) % 2 }, xs.groupByTo(HashMap(), { n(it) % 2 }, { "$it" }),
        xs.indexOfFirst { n(it) > 1 }, xs.indexOfLast { n(it) > 1 }, xs.map { n(it) }, xs.mapTo(ArrayList()) { n(it) }, xs.mapIndexed { i, x -> i * n(x) },
        xs.mapIndexedTo(ArrayList()) { i, x -> i * n(x) }, xs.maxBy { n(it) }, xs.maxByOrNull { -n(it) }, xs.maxOf { n(it) }, xs.maxOf { n(it) * 0.5 },
        xs.maxOf { n(it) * 0.5f }, xs.maxOfOrNull { n(it) }, xs.maxOfWith(reverseOrder()) { n(it) }, xs.maxOfWithOrNull(reverseOrder()) { n(it) },
        xs.minBy { n(it) }, xs.minByOrNull { -n(it) }, xs.minOf { n(it) }, xs.minOf { n(it) * 0.5 }, xs.minOf { n(it) * 0.5f }, xs.minOfOrNull { n(it) },
        xs.minOfWith(reverseOrder()) { n(it) }, xs.minOfWithOrNull(reverseOrder()) { n(it) }, xs.onEach { n(it) }.toList(),
        xs.onEachIndexed { i, x -> i + n(x) }.toList(), xs.partition { n(it) > 1 }, xs.reduce { a, x -> if (n(x) > 1) x else a },
        xs.reduceIndexed { i, a, x -> if (i > 1) x else a }, xs.reduceIndexedOrNull { i, a, x -> if (i > 1) x else a },
        xs.reduceOrNull { a, x -> if (n(x) > 1) x else a }, xs.reduceRight { x, a -> if (n(x) > 1) x else a },
        xs.reduceRightIndexed { i, x, a -> if (i > 1) x else a }, xs.reduceRightIndexedOrNull { i, x, a -> if (i > 1) x else a },
        xs.reduceRightOrNull { x, a -> if (n(x) > 1) x else a }, xs.runningFold(1) { a, x -> a + n(x) }, xs.runningFoldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.runningReduce { a, x -> if (n(x) > 1) x else a }, xs.runningReduceIndexed { i, a, x -> if (i > 1) x else a }, xs.scan(1) { a, x -> a + n(x) },
        xs.scanIndexed(1) { i, a, x -> a * i + n(x) }, xs.sortedBy { -n(it) }, xs.sortedByDescending { n(it) }, xs.sumBy { n(it) }, xs.sumByDouble { n(it) * 0.5 },
        xs.sumOf { n(it) }, xs.sumOf { n(it) * 0.5 }, xs.sumOf { n(it).toLong() }, xs.sumOf { n(it).toUInt() }, xs.zip(others) { a, b -> n(a) * n(b) },
        xs.allDistinctBy { n(it) }, xs.allEqualBy { n(it) }, xs.isSortedBy { n(it) }, xs.isSortedByDescending { n(it) },
    ))
    xs.forEach { print("${n(it)} ") }
    xs.forEachIndexed { i, x -> print("$i ${n(x)} ") }
    println()
}

fun array(xs: Array<String>, others: Array<String>) {
    show("array", listOf(
        xs.associateBy { n(it) }, xs.associateBy({ n(it) }, { "$it" }), xs.associateByTo(HashMap()) { n(it) }, xs.associate { n(it) to "$it" },
        xs.associateTo(HashMap()) { n(it) to "$it" }, xs.associateWith { n(it) }, xs.associateWithTo(HashMap()) { n(it) }, xs.all { n(it) > 0 },
        xs.any { n(it) > 2 }, xs.none { n(it) > 2 }, xs.count { n(it) > 1 }, xs.distinctBy { n(it) }, xs.dropWhile { n(it) < 2 }, xs.dropLastWhile { n(it) > 1 },
        xs.takeWhile { n(it) < 2 }, xs.takeLastWhile { n(it) > 1 }, xs.filter { n(it) > 1 }, xs.filterTo(ArrayList()) { n(it) > 1 }, xs.filterNot { n(it) > 1 },
        xs.filterNotTo(ArrayList()) { n(it) > 1 }, xs.filterIndexed { i, x -> i + n(x) > 2 }, xs.filterIndexedTo(ArrayList()) { i, x -> i + n(x) > 2 },
        xs.find { n(it) > 1 }, xs.findLast { n(it) > 1 }, xs.first { n(it) > 1 }, xs.firstOrNull { n(it) > 9 }, xs.firstNotNullOf { x -> n(x).takeIf { it > 1 } },
        xs.firstNotNullOfOrNull { x -> n(x).takeIf { it > 9 } }, xs.last { n(it) > 1 }, xs.lastOrNull { n(it) > 9 }, xs.single { n(it) == 3 },
        xs.singleOrNull { n(it) > 0 }, xs.flatMap { listOf(n(it), 0) }, xs.flatMapTo(ArrayList()) { listOf(n(it), 0) }, xs.flatMap { sequenceOf(n(it), 0) },
        xs.flatMapTo(ArrayList()) { sequenceOf(n(it), 0) }, xs.flatMapIndexed { i, x -> listOf(i, n(x)) },
        xs.flatMapIndexedTo(ArrayList()) { i, x -> listOf(i, n(x)) }, xs.fold(1) { a, x -> a * 3 + n(x) }, xs.foldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.foldRight(1) { x, a -> a * 3 + n(x) }, xs.foldRightIndexed(1) { i, x, a -> a * i + n(x) }, xs.groupBy { n(it) % 2 }, xs.groupBy({ n(it) % 2 }, { "$it" }),
        xs.groupByTo(HashMap()) { n(it) % 2 }, xs.groupByTo(HashMap(), { n(it) % 2 }, { "$it" }), xs.indexOfFirst { n(it) > 1 }, xs.indexOfLast { n(it) > 1 },
        xs.map { n(it) }, xs.mapTo(ArrayList()) { n(it) }, xs.mapIndexed { i, x -> i * n(x) }, xs.mapIndexedTo(ArrayList()) { i, x -> i * n(x) },
        xs.mapNotNull { x -> n(x).takeIf { it > 1 } }, xs.mapNotNullTo(ArrayList()) { x -> n(x).takeIf { it > 1 } },
        xs.mapIndexedNotNull { i, x -> n(x).takeIf { it > i } }, xs.mapIndexedNotNullTo(ArrayList()) { i, x -> n(x).takeIf { it > i } }, xs.maxBy { n(it) },
        xs.maxByOrNull { -n(it) }, xs.maxOf { n(it) }, xs.maxOf { n(it) * 0.5 }, xs.maxOf { n(it) * 0.5f }, xs.maxOfOrNull { n(it) },
        xs.maxOfWith(reverseOrder()) { n(it) }, xs.maxOfWithOrNull(reverseOrder()) { n(it) }, xs.minBy { n(it) }, xs.minByOrNull { -n(it) }, xs.minOf { n(it) },
        xs.minOf { n(it) * 0.5 }, xs.minOf { n(it) * 0.5f }, xs.minOfOrNull { n(it) }, xs.minOfWith(reverseOrder()) { n(it) },
        xs.minOfWithOrNull(reverseOrder()) { n(it) }, xs.onEach { n(it) }.toList(), xs.onEachIndexed { i, x -> i + n(x) }.toList(), xs.partition { n(it) > 1 },
        xs.reduce { a, x -> if (n(x) > 1) x else a }, xs.reduceIndexed { i, a, x -> if (i > 1) x else a }, xs.reduceIndexedOrNull { i, a, x -> if (i > 1) x else a },
        xs.reduceOrNull { a, x -> if (n(x) > 1) x else a }, xs.reduceRight { x, a -> if (n(x) > 1) x else a },
        xs.reduceRightIndexed { i, x, a -> if (i > 1) x else a }, xs.reduceRightIndexedOrNull { i, x, a -> if (i > 1) x else a },
        xs.reduceRightOrNull { x, a -> if (n(x) > 1) x else a }, xs.runningFold(1) { a, x -> a + n(x) }, xs.runningFoldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.runningReduce { a, x -> if (n(x) > 1) x else a }, xs.runningReduceIndexed { i, a, x -> if (i > 1) x else a }, xs.scan(1) { a, x -> a + n(x) },
        xs.scanIndexed(1) { i, a, x -> a * i + n(x) }, xs.sortedBy { -n(it) }, xs.sortedByDescending { n(it) }, xs.sumBy { n(it) }, xs.sumByDouble { n(it) * 0.5 },
        xs.sumOf { n(it) }, xs.sumOf { n(it) * 0.5 }, xs.sumOf { n(it).toLong() }, xs.sumOf { n(it).toUInt() }, xs.zip(others) { a, b -> n(a) * n(b) },
        xs.groupingBy { n(it) % 2 }.aggregate { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.aggregateTo(HashMap()) { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.fold(1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.fold({ k, _ -> k }) { _, a, x -> a + n(x) },
        xs.groupingBy { n(it) % 2 }.foldTo(HashMap(), 1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.reduce { _, a, x -> if (n(x) > 1) x else a },
        xs.groupingBy { n(it) % 2 }.reduceTo(HashMap()) { _, a, x -> if (n(x) > 1) x else a }, xs.allDistinctBy { n(it) }, xs.allEqualBy { n(it) },
        xs.isSortedBy { n(it) }, xs.isSortedByDescending { n(it) },
    ))
    xs.forEach { print("${n(it)} ") }
    xs.forEachIndexed { i, x -> print("$i ${n(x)} ") }
    println()
}

fun unsigned(xs: UIntArray, others: UIntArray) {
    show("unsigned", listOf(
        xs.associateBy { n(it) }, xs.associateBy({ n(it) }, { "$it" }), xs.associateByTo(HashMap()) { n(it) }, xs.associate { n(it) to "$it" },
        xs.associateTo(HashMap()) { n(it) to "$it" }, xs.associateWith { n(it) }, xs.associateWithTo(HashMap()) { n(it) }, xs.all { n(it) > 0 },
        xs.any { n(it) > 2 }, xs.none { n(it) > 2 }, xs.count { n(it) > 1 }, xs.distinctBy { n(it) }, xs.dropWhile { n(it) < 2 }, xs.dropLastWhile { n(it) > 1 },
        xs.takeWhile { n(it) < 2 }, xs.takeLastWhile { n(it) > 1 }, xs.filter { n(it) > 1 }, xs.filterTo(ArrayList()) { n(it) > 1 }, xs.filterNot { n(it) > 1 },
        xs.filterNotTo(ArrayList()) { n(it) > 1 }, xs.filterIndexed { i, x -> i + n(x) > 2 }, xs.filterIndexedTo(ArrayList()) { i, x -> i + n(x) > 2 },
        xs.find { n(it) > 1 }, xs.findLast { n(it) > 1 }, xs.first { n(it) > 1 }, xs.firstOrNull { n(it) > 9 }, xs.firstNotNullOf { x -> n(x).takeIf { it > 1 } },
        xs.firstNotNullOfOrNull { x -> n(x).takeIf { it > 9 } }, xs.last { n(it) > 1 }, xs.lastOrNull { n(it) > 9 }, xs.single { n(it) == 3 },
        xs.singleOrNull { n(it) > 0 }, xs.flatMap { listOf(n(it), 0) }, xs.flatMapTo(ArrayList()) { listOf(n(it), 0) }, xs.flatMap { sequenceOf(n(it), 0) },
        xs.flatMapTo(ArrayList()) { sequenceOf(n(it), 0) }, xs.flatMapIndexed { i, x -> listOf(i, n(x)) },
        xs.flatMapIndexedTo(ArrayList()) { i, x -> listOf(i, n(x)) }, xs.fold(1) { a, x -> a * 3 + n(x) }, xs.foldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.foldRight(1) { x, a -> a * 3 + n(x) }, xs.foldRightIndexed(1) { i, x, a -> a * i + n(x) }, xs.groupBy { n(it) % 2 }, xs.groupBy({ n(it) % 2 }, { "$it" }),
        xs.groupByTo(HashMap()) { n(it) % 2 }, xs.groupByTo(HashMap(), { n(it) % 2 }, { "$it" }), xs.indexOfFirst { n(it) > 1 }, xs.indexOfLast { n(it) > 1 },
        xs.map { n(it) }, xs.mapTo(ArrayList()) { n(it) }, xs.mapIndexed { i, x -> i * n(x) }, xs.mapIndexedTo(ArrayList()) { i, x -> i * n(x) },
        xs.mapNotNull { x -> n(x).takeIf { it > 1 } }, xs.mapNotNullTo(ArrayList()) { x -> n(x).takeIf { it > 1 } },
        xs.mapIndexedNotNull { i, x -> n(x).takeIf { it > i } }, xs.mapIndexedNotNullTo(ArrayList()) { i, x -> n(x).takeIf { it > i } }, xs.maxBy { n(it) },
        xs.maxByOrNull { -n(it) }, xs.maxOf { n(it) }, xs.maxOf { n(it) * 0.5 }, xs.maxOf { n(it) * 0.5f }, xs.maxOfOrNull { n(it) },
        xs.maxOfWith(reverseOrder()) { n(it) }, xs.maxOfWithOrNull(reverseOrder()) { n(it) }, xs.minBy { n(it) }, xs.minByOrNull { -n(it) }, xs.minOf { n(it) },
        xs.minOf { n(it) * 0.5 }, xs.minOf { n(it) * 0.5f }, xs.minOfOrNull { n(it) }, xs.minOfWith(reverseOrder()) { n(it) },
        xs.minOfWithOrNull(reverseOrder()) { n(it) }, xs.onEach { n(it) }.toList(), xs.onEachIndexed { i, x -> i + n(x) }.toList(), xs.partition { n(it) > 1 },
        xs.reduce { a, x -> if (n(x) > 1) x else a }, xs.reduceIndexed { i, a, x -> if (i > 1) x else a }, xs.reduceIndexedOrNull { i, a, x -> if (i > 1) x else a },
        xs.reduceOrNull { a, x -> if (n(x) > 1) x else a }, xs.reduceRight { x, a -> if (n(x) > 1) x else a },
        xs.reduceRightIndexed { i, x, a -> if (i > 1) x else a }, xs.reduceRightIndexedOrNull { i, x, a -> if (i > 1) x else a },
        xs.reduceRightOrNull { x, a -> if (n(x) > 1) x else a }, xs.runningFold(1) { a, x -> a + n(x) }, xs.runningFoldIndexed(1) { i, a, x -> a * i + n(x) },
        xs.runningReduce { a, x -> if (n(x) > 1) x else a }, xs.runningReduceIndexed { i, a, x -> if (i > 1) x else a }, xs.scan(1) { a, x -> a + n(x) },
        xs.scanIndexed(1) { i, a, x -> a * i + n(x) }, xs.sortedBy { -n(it) }, xs.sortedByDescending { n(it) }, xs.sumByDouble { n(it) * 0.5 }, xs.sumOf { n(it) },
        xs.sumOf { n(it) * 0.5 }, xs.sumOf { n(it).toLong() }, xs.sumOf { n(it).toUInt() }, xs.zip(others) { a, b -> n(a) * n(b) },
        xs.zipWithNext { a, b -> n(a) - n(b) }, xs.groupingBy { n(it) % 2 }.aggregate { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.aggregateTo(HashMap()) { k, a: Int?, x, first -> if (first) k else a!! + n(x) },
        xs.groupingBy { n(it) % 2 }.fold(1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.fold({ k, _ -> k }) { _, a, x -> a + n(x) },
        xs.groupingBy { n(it) % 2 }.foldTo(HashMap(), 1) { a, x -> a + n(x) }, xs.groupingBy { n(it) % 2 }.reduce { _, a, x -> if (n(x) > 1) x else a },
        xs.groupingBy { n(it) % 2 }.reduceTo(HashMap()) { _, a, x -> if (n(x) > 1) x else a }, xs.allDistinctBy { n(it) }, xs.allEqualBy { n(it) },
        xs.isSortedBy { n(it) }, xs.isSortedByDescending { n(it) },
    ))
    xs.forEach { print("${n(it)} ") }
    xs.forEachIndexed { i, x -> print("$i ${n(x)} ") }
    println()
}

fun map(xs: Map<String, Int>, more: MutableMap<String, Int>) {
    show("map", listOf(
        xs.all { (_, v) -> v > 0 }, xs.any { it.value > 1 }, xs.none { it.value > 1 }, xs.count { it.value > 1 }, xs.filter { it.value > 1 }, xs.filterKeys { it > "a" },
        xs.filterNot { it.value > 1 }, xs.filterNotTo(HashMap()) { it.value > 1 }, xs.filterTo(HashMap()) { it.value > 1 }, xs.filterValues { it > 1 },
        xs.firstNotNullOf { it.key }, xs.firstNotNullOfOrNull { it.key }, xs.flatMap { listOf(it.key, it.value) }, xs.flatMap { sequenceOf(it.key) }, xs.flatMapTo(ArrayList()) { listOf(it.key) },
        xs.getOrElse("z") { 7 }, xs.map { it.value }, xs.mapKeys { it.key + "k" }, xs.mapKeysTo(HashMap()) { it.key + "k" }, xs.mapNotNull { it.key }, xs.mapNotNullTo(ArrayList()) { it.key },
        xs.mapTo(ArrayList()) { it.key }, xs.mapValues { it.value + 1 }, xs.mapValuesTo(HashMap()) { it.value + 1 }, xs.maxBy { it.value }, xs.maxByOrNull { it.value }, xs.maxOf { it.value },
        xs.maxOfOrNull { it.value }, xs.maxOfWith(naturalOrder()) { it.value }, xs.maxOfWithOrNull(naturalOrder()) { it.value }, xs.minBy { it.value }, xs.minByOrNull { it.value }, xs.minOf { it.value },
        xs.minOfOrNull { it.value }, xs.minOfWith(naturalOrder()) { it.value }, xs.minOfWithOrNull(naturalOrder()) { it.value }, xs.onEach { n(it.key) }, xs.onEachIndexed { i, x -> i + x.value },
        more.getOrPut("n") { 9 }, more.toString(), buildMap { put(1, 2) }, buildList { add(1) }, buildSet { add(1) },
    ))
}

class Closed(val name: String) : java.io.Closeable, AutoCloseable {
    override fun close() { print("$name closed; ") }
}

fun others() {
    val file = java.io.File.createTempFile("inline", ".txt")
    file.writeText("one\ntwo\n")
    show("others", listOf(
        List(3) { it }, MutableList(3) { it }, Array(3) { it }.toList(), 1.let { it + 1 }, 1.run { this + 1 }, run { 1 }, with(1) { this + 1 }, StringBuilder("a").apply { append("b") }.toString(), 1.also { print("also; ") },
        1.takeIf { it > 1 }, 1.takeUnless { it > 1 }, runCatching { error("no") }.isFailure, 1.runCatching { this }.getOrThrow(), Result.success(1).map { it + 1 }, Result.success(1).mapCatching { it + 1 },
        Result.failure<Int>(Exception()).getOrElse { 5 }, Result.success(1).fold({ it }, { 0 }), Result.failure<Int>(Exception()).recover { 6 }, Result.failure<Int>(Exception()).recoverCatching { 7 },
        Result.success(1).onSuccess { print("success; ") }, Result.success(1).onFailure { print("failure; ") }, synchronized(file) { 1 }, "".ifEmpty { "e" }, " ".ifBlank { "b" }, emptyList<Int>().ifEmpty { listOf(1) },
        "a-b".replace(Regex("[ab]")) { it.value + it.value }, "abc".replaceFirstChar { it.uppercase() }, "a b".trim { it == 'a' }, buildString { append(1) }, listOf(1, 2).getOrElse(5) { it }, listOf(1).elementAtOrElse(5) { it },
        Closed("a").use { it.name }, runCatching { Closed("b").use { error("in use") } }.isFailure, file.useLines { it.toList() }, file.reader().use { it.readText().length }, file.bufferedReader().useLines { it.count() }, file.delete(),
        compareBy<String> { it.length }.compare("a", "b"), compareByDescending<String> { it.length }.compare("a", "bb"), compareBy<String> { it.length }.thenBy { it }.compare("a", "b"),
        compareBy<String> { it.length }.thenByDescending { it }.compare("a", "b"), compareBy<String> { it.length }.thenComparator { a, b -> b.compareTo(a) }.compare("a", "b"),
        compareBy<String, Int>(reverseOrder()) { it.length }.compare("a", "bb"), compareBy<String> { it.length }.thenBy(reverseOrder()) { it }.compare("a", "b"), listOf(3, 1).binarySearchBy(3) { it }, Iterable { listOf(1).iterator() }.toList(), Sequence { listOf(1).iterator() }.toList(),
        mutableListOf(3, 1, 2).apply { sortBy { it } }, mutableListOf(3, 1, 2).apply { sortByDescending { it } }, arrayOf(3, 1, 2).apply { sortBy { it } }.toList(), 1.javaClass, enumValues<LazyThreadSafetyMode>().size, enumValueOf<LazyThreadSafetyMode>("NONE"),
    ))
    // A jump out of the block closes too.
    listOf(1, 2).forEach { Closed("c$it").use { c -> if (c.name == "c1") return@forEach; print("used; ") } }
    listOf(1, 2).forEachIndexed { i, x -> print("$i $x; ") }
    repeat(2) { print("$it; ") }
    println()
}

fun main() {
    iterable(listOf(3, 1, 2, 1), listOf(3, 1, 2, 1))
    list(listOf("abc", "a", "bc", "d"), listOf("abc", "a", "bc", "d"))
    sequence(sequenceOf(3, 1, 2, 1), sequenceOf(3, 1, 2, 1))
    chars("cabA", "cabA")
    ints(intArrayOf(3, 1, 2, 1), intArrayOf(3, 1, 2, 1))
    array(arrayOf("abc", "a", "bc", "d"), arrayOf("abc", "a", "bc", "d"))
    unsigned(uintArrayOf(3u, 1u, 2u, 1u), uintArrayOf(3u, 1u, 2u, 1u))
    map(mapOf("a" to 1, "b" to 2), linkedMapOf("a" to 1))
    others()
}
