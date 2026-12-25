package com.kazumaproject.domain

import com.kazumaproject.data.symbol.SymbolCategory
import org.junit.Assert.assertTrue
import org.junit.Test

class StandardSymbolCatalogTest {

    @Test
    fun catalogIncludesCommonMobileImeSymbolsAcrossMajorCategories() {
        val brackets = StandardSymbolCatalog.byCategory[SymbolCategory.BRACKETS_AND_QUOTES].orEmpty()
        assertTrue(brackets.containsAll(listOf("「", "」", "『", "』", "【", "】", "（", "）")))

        val arrows = StandardSymbolCatalog.byCategory[SymbolCategory.ARROWS].orEmpty()
        assertTrue(arrows.containsAll(listOf("→", "←", "↑", "↓", "⇒", "⇔", "⇨")))

        val math = StandardSymbolCatalog.byCategory[SymbolCategory.MATH_AND_UNITS].orEmpty()
        assertTrue(math.containsAll(listOf("＋", "－", "×", "÷", "＝", "≠", "≒", "±", "℃", "㎞")))

        val enclosed = StandardSymbolCatalog.byCategory[SymbolCategory.ENCLOSED_CHARACTERS].orEmpty()
        assertTrue(enclosed.containsAll(listOf("①", "⑩", "⑳", "㈱", "㋿")))

        val icons = StandardSymbolCatalog.byCategory[SymbolCategory.PICTOGRAPHS_AND_ICONS].orEmpty()
        assertTrue(icons.containsAll(listOf("☑", "✓", "⚠", "☀", "♥")))
    }
}
