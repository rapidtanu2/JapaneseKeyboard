package com.kazumaproject.domain

import com.kazumaproject.data.symbol.SymbolCategory

/**
 * Complete built-in list of half-width (Hankaku) symbols so the symbol panel
 * exposes all standard ASCII punctuation/operators and half-width kana symbols
 * regardless of dictionary asset coverage.
 */
object HankakuSymbolCatalog {
    val defaultSymbols: List<String> = listOf(
        "!", "?", "@", "#", "$", "%", "&", "*",
        "+", "-", "=", "/", "\\", "_", "~", "^",
        "|", ":", ";", ",", ".", "'", "\"", "`",
        "(", ")", "[", "]", "{", "}", "<", ">",
        "¥", "｡", "｢", "｣", "､", "･", "ｰ", "ﾞ", "ﾟ"
    )
}
