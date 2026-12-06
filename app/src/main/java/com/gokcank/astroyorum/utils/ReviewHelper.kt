package com.gokcank.astroyorum.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Triggers the Google Play In-App Review flow gently after a completed reading,
 * guarded by a session flag and a 14-day cooldown.
 */
object ReviewHelper {
    private const val PREFS_NAME = "astro_review_prefs"
    private const val KEY_LAST_PROMPT_MS = "last_review_prompt_ms"
    private const val COOLDOWN_MS = 14L * 24 * 60 * 60 * 1000L

    private var requestedInSession = false

    fun requestReviewIfEligible(activity: Activity?) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) return
        if (requestedInSession) return

        val prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastPrompt = prefs.getLong(KEY_LAST_PROMPT_MS, 0L)
        if (now - lastPrompt < COOLDOWN_MS) return

        requestedInSession = true
        try {
            val manager = ReviewManagerFactory.create(activity)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    prefs.edit { putLong(KEY_LAST_PROMPT_MS, now) }
                    manager.launchReviewFlow(activity, task.result)
                }
            }
        } catch (e: Exception) {
            Log.w("ReviewHelper", "In-App Review başlatılamadı", e)
        }
    }
}
