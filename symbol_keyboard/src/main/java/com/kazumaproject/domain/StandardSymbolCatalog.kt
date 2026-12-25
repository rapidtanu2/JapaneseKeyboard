package com.kazumaproject.domain

import com.kazumaproject.data.symbol.SymbolCategory

/**
 * Built-in catalog of standard mobile-IME symbols across major categories so common
 * brackets, arrows, math/units, enclosed numbers, Roman numerals, box drawing, and icons
 * are always available even if missing from the compiled dictionary asset.
 */
object StandardSymbolCatalog {

    val byCategory: Map<SymbolCategory, List<String>> = mapOf(
        SymbolCategory.Hankaku to HankakuSymbolCatalog.defaultSymbols,
        SymbolCategory.BRACKETS_AND_QUOTES to listOf(
            "「", "」", "『", "』", "（", "）", "【", "】",
            "〔", "〕", "［", "］", "｛", "｝", "〈", "〉",
            "《", "》", "“", "”", "‘", "’", "〝", "〟",
            "«", "»", "‹", "›"
        ),
        SymbolCategory.PUNCTUATION_AND_DIACRITICS to listOf(
            "、", "。", "，", "．", "・", "：", "；", "？",
            "！", "〜", "～", "…", "‥", "ー", "‐", "―",
            "−", "゛", "゜", "´", "｀", "¨", "＾", "￣",
            "＿", "々", "〆", "〇", "〃", "仝", "ヽ", "ヾ",
            "ゝ", "ゞ"
        ),
        SymbolCategory.GENERAL to listOf(
            "※", "〒", "★", "☆", "○", "●", "◎", "◇",
            "◆", "□", "■", "△", "▲", "▽", "▼", "♪",
            "♩", "♫", "♬", "♭", "♯", "†", "‡", "¶",
            "§", "＊", "＠", "＆", "＃", "＄", "％", "￥",
            "€", "£", "¢", "°", "′", "″"
        ),
        SymbolCategory.ARROWS to listOf(
            "→", "←", "↑", "↓", "↔", "↕", "↗", "↘",
            "↙", "↖", "⇒", "⇐", "⇑", "⇓", "⇔", "⇨",
            "⇦", "⇧", "⇩", "⤴", "⤵", "↪", "↩"
        ),
        SymbolCategory.MATH_AND_UNITS to listOf(
            "＋", "－", "×", "÷", "＝", "≠", "≒", "＜",
            "＞", "≦", "≧", "±", "∞", "∴", "∵", "∝",
            "√", "∫", "∮", "∑", "∏", "∂", "∇", "∈",
            "∋", "⊆", "⊇", "⊂", "⊃", "∪", "∩", "∧",
            "∨", "¬", "∀", "∃", "∠", "⊥", "⌒", "℃",
            "℉", "％", "‰", "㎜", "㎝", "㎞", "㎡", "㎥",
            "㎎", "㎏", "㎖", "㎗", "ℓ", "㏄"
        ),
        SymbolCategory.GEOMETRIC_SHAPES to listOf(
            "○", "●", "◎", "◇", "◆", "□", "■", "△",
            "▲", "▽", "▼", "◁", "◀", "▷", "▶", "◈",
            "◉", "◊", "◌", "◍", "◐", "◑", "◒", "◓"
        ),
        SymbolCategory.ROMAN_NUMERALS to listOf(
            "Ⅰ", "Ⅱ", "Ⅲ", "Ⅳ", "Ⅴ", "Ⅵ", "Ⅶ", "Ⅷ",
            "Ⅸ", "Ⅹ", "Ⅺ", "Ⅻ", "ⅰ", "ⅱ", "ⅲ", "ⅳ",
            "ⅴ", "ⅵ", "ⅶ", "ⅷ", "ⅸ", "ⅹ", "ⅺ", "ⅻ"
        ),
        SymbolCategory.ENCLOSED_CHARACTERS to listOf(
            "①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨", "⑩",
            "⑪", "⑫", "⑬", "⑭", "⑮", "⑯", "⑰", "⑱", "⑲", "⑳",
            "㉑", "㉒", "㉓", "㉔", "㉕", "㉖", "㉗", "㉘", "㉙", "㉚",
            "Ⓐ", "Ⓑ", "Ⓒ", "Ⓓ", "Ⓔ", "Ⓕ", "Ⓖ", "Ⓗ", "Ⓘ", "Ⓙ",
            "ⓐ", "ⓑ", "ⓒ", "ⓓ", "ⓔ", "ⓕ", "ⓖ", "ⓗ", "ⓘ", "ⓙ",
            "㈱", "㈲", "㈳", "㈴", "㈵", "㈶", "㈷", "㈸", "㈹", "㈺",
            "㋿", "㍻", "㍼", "㍽", "㍾"
        ),
        SymbolCategory.BOX_DRAWING to listOf(
            "─", "│", "┌", "┐", "┘", "└", "├", "┬",
            "┤", "┴", "┼", "━", "┃", "┏", "┓", "┛",
            "┗", "┣", "┳", "┫", "┻", "╋"
        ),
        SymbolCategory.PICTOGRAPHS_AND_ICONS to listOf(
            "☀", "☁", "☂", "☃", "♠", "♥", "♦", "♣",
            "♤", "♡", "♢", "♧", "♨", "☎", "☏", "☑",
            "☒", "✓", "✔", "✕", "✖", "✗", "✘", "⚠",
            "⚡", "✈", "✉", "✏", "✂"
        )
    )
}
