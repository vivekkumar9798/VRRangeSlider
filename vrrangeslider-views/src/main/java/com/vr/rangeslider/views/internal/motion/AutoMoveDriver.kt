package com.vr.rangeslider.views.internal.motion

import android.animation.TimeAnimator
import com.vr.rangeslider.core.motion.AutoMove

internal class AutoMoveDriver(
    private val onFrame: (List<Float>) -> Unit,
    private val onEnd: (completed: Boolean) -> Unit,
) {
    private var animator: TimeAnimator? = null

    val isRunning: Boolean get() = animator != null

    fun start(move: AutoMove) {
        cancel()
        val next = TimeAnimator()
        animator = next
        next.setTimeListener { _, total, _ ->
            onFrame(move.valuesAt(total))
            if (animator === next && move.isFinished(total)) finish(completed = true)
        }
        onFrame(move.valuesAt(0))
        if (animator === next) next.start()
    }

    fun cancel() {
        if (animator != null) finish(completed = false)
    }

    private fun finish(completed: Boolean) {
        val running = animator ?: return
        animator = null
        running.setTimeListener(null)
        running.cancel()
        onEnd(completed)
    }
}
