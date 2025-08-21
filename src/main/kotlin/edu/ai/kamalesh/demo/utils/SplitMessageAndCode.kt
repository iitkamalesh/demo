package edu.ai.kamalesh.demo.utils

fun splitMessageAndCode(raw: String): Pair<String, String?> {
    val regex = Regex("```(\\w+)?\\s*([\\s\\S]*?)```", RegexOption.MULTILINE)
    val matches = regex.findAll(raw).toList()

    val code = if (matches.isNotEmpty()) {
        matches.joinToString("\n\n") { it.groups[2]?.value?.trim() ?: "" }
    } else null

    // remove code blocks from raw to keep only description
    var message = regex.replace(raw, "").trim()

    // convert "\n" into real newlines
    message = message.replace("\\n", "\n")

    return message to code
}