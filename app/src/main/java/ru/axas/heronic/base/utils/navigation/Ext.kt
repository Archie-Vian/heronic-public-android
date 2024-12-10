package ru.axas.heronic.base.utils.navigation

// TODO - эту функцию можно использовать для обоих случаев
fun String.addArgs(vararg args: String) = if (args.isEmpty()) {
    this
} else {
    val argsString = args.joinToString(prefix = "?", separator = ",") { "$it={$it}" }
    "$this$argsString"
}

inline fun <reified T> String.addArgs(vararg args: Pair<String, T?>) = if (args.isEmpty()) {
    this
} else {
    val argsString = args.joinToString(prefix = "?", separator = ",") { "${it.first}=${it.second}" }
    "$this$argsString"
}

fun String.setNameNavArguments(vararg str: String) = if (str.isEmpty()) this
else str.joinToString(prefix = "?", separator = ",") { "$it=$it" }

fun String.sendArgs(arg: Any?) = "$this=$arg"