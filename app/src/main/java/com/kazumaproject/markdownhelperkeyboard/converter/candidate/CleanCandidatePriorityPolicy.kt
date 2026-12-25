package com.kazumaproject.markdownhelperkeyboard.converter.candidate

/**
 * Ensures valid exact-reading candidates (`correctionMask == ConversionCorrection.NONE`) are not
 * crowded out or outranked by typo-corrected (`JAPANESE_FLICK`) or omission-searched (`OMISSION`)
 * candidates when an exact-reading dictionary conversion exists within a reasonable score gap.
 *
 * Why this is needed:
 * - High-frequency words via flick typo / dakuten omission (e.g. `げんこうかむり` -> `現行管理`,
 *   `原稿管理`, `現行が無理`) can have lower raw Viterbi cost than lower-frequency exact-reading
 *   nouns (`現行カムリ`), filling all `n = 4` display slots with typo candidates.
 * - [CleanOmissionQuotaPolicy] only runs when `candidates[0].correctionMask == NONE` and
 *   `targetSlots >= 3`. When Rank #1 is already taken by a typo/omission candidate, it returns
 *   early without rescuing clean exact-reading candidates.
 */
internal object CleanCandidatePriorityPolicy {

    const val MIN_POOL_N: Int = 12
    const val MAX_CLEAN_RESCUE_GAP: Int = 6000
    const val MAX_PROMOTED_CLEAN: Int = 2

    fun searchPoolSize(
        requestedN: Int,
        typoCorrectionEnabled: Boolean,
        omissionSearchEnabled: Boolean,
    ): Int {
        if (requestedN <= 0) return requestedN
        return if ((typoCorrectionEnabled || omissionSearchEnabled) && requestedN < MIN_POOL_N) {
            MIN_POOL_N
        } else {
            requestedN
        }
    }

    fun prioritize(
        input: String,
        candidates: List<Candidate>,
        targetCount: Int = candidates.size,
    ): List<Candidate> {
        if (candidates.size <= 1 || targetCount <= 0) return candidates.take(targetCount.coerceAtLeast(0))

        val top = candidates[0]
        val topIsTypoOrOmission =
            (top.correctionMask and (ConversionCorrection.JAPANESE_FLICK or ConversionCorrection.OMISSION)) != 0
        if (!topIsTypoOrOmission) {
            return CleanOmissionQuotaPolicy.prioritize(candidates, targetSlots = targetCount)
                .take(targetCount)
        }

        // Find clean exact-reading dictionary conversions (not literal hiragana fallback and not incomplete tail).
        val cleanIndices = ArrayList<Int>(4)
        for (i in 1 until candidates.size) {
            val c = candidates[i]
            if (c.correctionMask != ConversionCorrection.NONE) continue
            if (c.string == input) continue
            if (c.tailIncompleteSignal) continue
            if (c.score - top.score > MAX_CLEAN_RESCUE_GAP) continue
            cleanIndices.add(i)
        }
        if (cleanIndices.isEmpty()) {
            return candidates.take(targetCount)
        }

        val reordered = ArrayList<Candidate>(candidates.size)
        val used = HashSet<String>(candidates.size * 2)
        val promoteLimit = minOf(MAX_PROMOTED_CLEAN, (targetCount - 1).coerceAtLeast(1))
        // Promote up to `promoteLimit` best clean candidates ahead of typo/omission candidates,
        // leaving remaining slots for high-scoring typo/omission rescues (e.g. `せんせあ -> 先生`).
        var promoted = 0
        for (idx in cleanIndices) {
            if (promoted >= promoteLimit) break
            val c = candidates[idx]
            if (used.add(c.string)) {
                reordered.add(c)
                promoted++
            }
        }
        for (c in candidates) {
            if (used.add(c.string)) {
                reordered.add(c)
            }
        }
        return if (promoted > 0) {
            // Keep promoted clean slots at the front while preserving remaining typo/omission slots.
            reordered.take(targetCount)
        } else {
            CleanOmissionQuotaPolicy.prioritize(reordered, targetSlots = targetCount)
                .take(targetCount)
        }
    }
}
