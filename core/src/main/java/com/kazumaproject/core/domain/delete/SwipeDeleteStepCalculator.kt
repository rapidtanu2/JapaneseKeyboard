package com.kazumaproject.core.domain.delete

/**
 * Shared step calculator for left-swipe word/clause deletion on the delete key.
 * Dragging left beyond [activationThresholdPx] activates and increments steps per [stepPx];
 * dragging back right near the origin cancels (returns 0).
 */
object SwipeDeleteStepCalculator {

    fun calculateSteps(
        deltaX: Float,
        activationThresholdPx: Float,
        stepPx: Float,
        currentlyActive: Boolean
    ): Int {
        val safeActivation = activationThresholdPx.coerceAtLeast(1f)
        val safeStep = stepPx.coerceAtLeast(1f)
        if (!currentlyActive) {
            if (deltaX > -safeActivation) return 0
            return 1 + ((-deltaX - safeActivation) / safeStep).toInt()
        }
        val cancelThreshold = -safeActivation * 0.5f
        if (deltaX >= cancelThreshold) return 0
        val effectiveLeft = (-deltaX - safeActivation).coerceAtLeast(0f)
        return 1 + (effectiveLeft / safeStep).toInt()
    }
}
