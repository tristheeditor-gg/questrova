package com.example.data

import android.content.Context
import java.security.MessageDigest

enum class LearningActivity { GUIDED, INDEPENDENT, KNOWLEDGE }

data class LessonProgress(val passed: Set<LearningActivity> = emptySet()) {
    val completed: Boolean get() = LearningActivity.entries.all { it in passed }
    fun pass(activity: LearningActivity): LessonProgress = copy(passed = passed + activity)
}

/** Local-only storage, isolated by authenticated account. */
class LearningProgressStore(context: Context, uid: String) {
    private val accountKey = MessageDigest.getInstance("SHA-256")
        .digest(uid.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
    private val prefs = context.applicationContext.getSharedPreferences(
        "pyquest_learning_$accountKey", Context.MODE_PRIVATE
    )

    fun progress(lessonId: String): LessonProgress =
        LessonProgress(LearningActivity.entries.filter {
            prefs.getBoolean("passed:$lessonId:${it.name}", false)
        }.toSet())

    fun pass(lessonId: String, activity: LearningActivity) {
        prefs.edit().putBoolean("passed:$lessonId:${activity.name}", true).apply()
    }

    fun code(id: String, fallback: String): String =
        prefs.getString("code:$id", fallback) ?: fallback

    fun input(id: String, fallback: String): String =
        prefs.getString("input:$id", fallback) ?: fallback

    fun saveCode(id: String, value: String) {
        prefs.edit().putString("code:$id", value.take(2000)).apply()
    }

    fun saveInput(id: String, value: String) {
        prefs.edit().putString("input:$id", value.take(2000)).apply()
    }
    fun assessmentBestTheory(): Int = prefs.getInt("assessment:v1:theory", 0)
    fun assessmentBestCoding(): Int = prefs.getInt("assessment:v1:coding", 0)
    fun assessmentEarned(): Boolean = prefs.getBoolean("assessment:v1:earned", false)

    fun recordAssessment(score: com.example.curriculum.AssessmentScore) {
        prefs.edit()
            .putInt("assessment:v1:theory", maxOf(assessmentBestTheory(), score.theory))
            .putInt("assessment:v1:coding", maxOf(assessmentBestCoding(), score.coding))
            .putBoolean("assessment:v1:earned", assessmentEarned() || score.passed)
            .apply()
    }

    fun intermediateBestTheory(): Int = prefs.getInt("assessment:intermediate:v1:theory", 0)
    fun intermediateBestCoding(): Int = prefs.getInt("assessment:intermediate:v1:coding", 0)
    fun intermediateEarned(): Boolean = prefs.getBoolean("assessment:intermediate:v1:earned", false)

    fun recordIntermediateAssessment(score: com.example.curriculum.IntermediateAssessmentScore) {
        prefs.edit()
            .putInt("assessment:intermediate:v1:theory", maxOf(intermediateBestTheory(), score.theory))
            .putInt("assessment:intermediate:v1:coding", maxOf(intermediateBestCoding(), score.coding))
            .putBoolean("assessment:intermediate:v1:earned", intermediateEarned() || score.passed)
            .apply()
    }
}
