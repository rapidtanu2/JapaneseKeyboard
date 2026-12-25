package com.kazumaproject.markdownhelperkeyboard.gemma

/**
 * Helper for building on-device LLM prompts and parsing synonym/paraphrase lists
 * for long-press candidate expansion (#414).
 */
object GemmaSynonymHelper {

    fun buildPrompt(sourceText: String): String =
        "「$sourceText」の類語・言い換え表現を日本語で最大6個、解説や番号なしで1行に1つずつ出力してください。"

    fun parseSynonyms(rawOutput: String, originalText: String, maxItems: Int = 8): List<String> {
        if (rawOutput.isBlank()) return emptyList()
        val normalizedOriginal = originalText.trim()
        val seen = linkedSetOf<String>()
        rawOutput
            .lineSequence()
            .flatMap { line -> line.split('、', ',').asSequence() }
            .forEach { rawToken ->
                val cleaned = rawToken
                    .trim()
                    .replace(Regex("""^[\d０-９]+[.)．、:\s]+"""), "")
                    .replace(Regex("""^[・•\-*＊●○◎▶▷]+\s*"""), "")
                    .trim('"', '\'', '「', '」', '『', '』', ' ')
                if (cleaned.isNotBlank() &&
                    cleaned != normalizedOriginal &&
                    cleaned.length <= 40
                ) {
                    seen += cleaned
                }
            }
        return seen.take(maxItems)
    }
}
