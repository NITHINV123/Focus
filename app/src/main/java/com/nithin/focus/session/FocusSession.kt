package com.nithin.focus.session

/**
 * The time right now, read from both of the phone's clocks.
 *
 * @property wallMillis the normal date and time, which the user can change
 * @property elapsedMillis time since the phone started, which the user cannot change
 * @property bootCount how many times the phone has started
 */
data class TimeSnapshot(
    val wallMillis: Long,
    val elapsedMillis: Long,
    val bootCount: Int,
)

/** One running study session. */
data class FocusSession(
    val blockedPackages: Set<String>,
    val durationMillis: Long,
    val startedAt: TimeSnapshot,
) {
    /**
     * Uses the clock that the user cannot change, so moving the phone's time forward
     * does not end a session. That clock resets on a restart, so then the date is used.
     */
    fun focusedMillis(now: TimeSnapshot): Long {
        val sameBoot = now.bootCount == startedAt.bootCount
        val passed = if (sameBoot) {
            now.elapsedMillis - startedAt.elapsedMillis
        } else {
            now.wallMillis - startedAt.wallMillis
        }
        return passed.coerceIn(0, durationMillis)
    }

    fun remainingMillis(now: TimeSnapshot): Long = durationMillis - focusedMillis(now)

    fun isFinished(now: TimeSnapshot): Boolean = remainingMillis(now) == 0L

    fun blocks(packageName: String?): Boolean = packageName in blockedPackages
}
