package com.kazumaproject.markdownhelperkeyboard.ime_service

import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteSwipeWordSelectorTest {

    @Test
    fun calculateSwipeStepsActivatesExpandsAndCancels() {
        val activation = 48f
        val step = 36f

        assertEquals(0, DeleteSwipeWordSelector.calculateSwipeSteps(-20f, activation, step, false))
        assertEquals(1, DeleteSwipeWordSelector.calculateSwipeSteps(-48f, activation, step, false))
        assertEquals(2, DeleteSwipeWordSelector.calculateSwipeSteps(-84f, activation, step, false))
        assertEquals(3, DeleteSwipeWordSelector.calculateSwipeSteps(-120f, activation, step, false))

        // Dragging back right shrinks steps and cancels near origin.
        assertEquals(1, DeleteSwipeWordSelector.calculateSwipeSteps(-40f, activation, step, true))
        assertEquals(0, DeleteSwipeWordSelector.calculateSwipeSteps(-20f, activation, step, true))
    }

    @Test
    fun computeSelectionLengthSelectsEnglishWordsAndJapaneseClauses() {
        val boundaries = setOf('、', '。', ',', '.', '!', '?')

        val english = "hello world test"
        assertEquals("test".length, DeleteSwipeWordSelector.computeSelectionLength(english, 1, boundaries))
        assertEquals("world test".length, DeleteSwipeWordSelector.computeSelectionLength(english, 2, boundaries))
        assertEquals(english.length, DeleteSwipeWordSelector.computeSelectionLength(english, 3, boundaries))

        val japanese = "今日は東京に行く。"
        assertEquals("。".length, DeleteSwipeWordSelector.computeSelectionLength(japanese, 1, boundaries))
        assertEquals("行く。".length, DeleteSwipeWordSelector.computeSelectionLength(japanese, 2, boundaries))
        assertEquals("に行く。".length, DeleteSwipeWordSelector.computeSelectionLength(japanese, 3, boundaries))
        assertEquals("東京に行く。".length, DeleteSwipeWordSelector.computeSelectionLength(japanese, 4, boundaries))
    }
}
