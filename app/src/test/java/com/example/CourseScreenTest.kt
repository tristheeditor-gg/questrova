package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.curriculum.CourseData
import com.example.ui.screens.CourseScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.theme.PyQuestTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CourseScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `course opens the published lesson without Firebase`() {
        var opened = ""
        compose.setContent { PyQuestTheme { CourseScreen(onOpenLesson = { opened = it }) } }
        compose.onNodeWithTag("open_intro-first-program").performClick()
        assertEquals("intro-first-program", opened)
    }

    @Test
    fun `unknown lesson gives an explicit route back`() {
        var returned = false
        compose.setContent {
            PyQuestTheme { LessonScreen(null, onBack = { returned = true }, onOpenPlayground = { _, _ -> }) }
        }
        compose.onNodeWithText("Lesson unavailable").assertIsDisplayed()
        compose.onNodeWithText("Back to course").performClick()
        assertEquals(true, returned)
    }

    @Test
    fun `playground handoff uses the actual example`() {
        var openedCode = ""
        val lesson = CourseData.lessons.first()
        compose.setContent {
            PyQuestTheme { LessonScreen(lesson, onBack = {}, onOpenPlayground = { code, _ -> openedCode = code }) }
        }
        compose.onNodeWithTag("lesson_open_playground").performScrollTo().performClick()
        assertEquals(lesson.example.code, openedCode)
    }

    @Test
    fun `guided solution is hidden until all hints and explicit reveal`() {
        val lesson = CourseData.lessons.first()
        val hintTag = "${lesson.id}-guided_hint"
        val solutionTag = "${lesson.id}-guided_solution"
        compose.setContent {
            PyQuestTheme { LessonScreen(lesson, onBack = {}, onOpenPlayground = { _, _ -> }) }
        }
        compose.onNodeWithTag(hintTag).performScrollTo()
        compose.onNodeWithTag(solutionTag).assertDoesNotExist()
        repeat(3) { compose.onNodeWithTag(hintTag).performScrollTo().performClick() }
        compose.onNodeWithTag(solutionTag).performScrollTo().performClick()
        compose.onNodeWithText(lesson.guidedExercise.solutionExplanation).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `guided and independent exercises start with different code`() {
        val lesson = CourseData.lessons.first()
        var openedCode = "not opened"
        compose.setContent {
            PyQuestTheme { LessonScreen(lesson, onBack = {}, onOpenPlayground = { code, _ -> openedCode = code }) }
        }
        compose.onNodeWithTag("${lesson.id}-guided_playground").performScrollTo().performClick()
        assertEquals(lesson.guidedExercise.starterCode, openedCode)
        compose.onNodeWithTag("${lesson.id}-independent_playground").performScrollTo().performClick()
        assertEquals("", openedCode)
    }
}
