package lib

fun List<Int>.product() = fold(1) { acc, n -> acc * n }
