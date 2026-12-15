package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.components.PythonCodeEditor
import com.example.ui.screens.PythonReferenceScreen
import com.example.ui.screens.BeginnerProjectsScreen
import com.example.ui.theme.PyQuestTheme
import com.example.data.LearningProgressStore
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class AcademyUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun referenceSearchAndClear() {
        compose.setContent {
            PyQuestTheme { PythonReferenceScreen(onBack = {}, onReview = {}) }
        }
        val search = compose.onNode(hasSetTextAction())
        search.performTextInput("json")
        compose.onNodeWithText("1 reference entry").assertExists()
        compose.onNodeWithText("Parse JSON").assertExists()
        search.performTextReplacement("xyz123")
        compose.onNodeWithText("0 reference entries").assertExists()
        compose.onNodeWithText("Clear").performClick()
        compose.onNodeWithText("37 reference entries").assertExists()
    }

    @Test fun editorReplacementAndQuickInsert() {
        compose.setContent {
            var code by remember { mutableStateOf("print(1)") }
            PyQuestTheme {
                Column {
                    PythonCodeEditor(code = code, onCodeChange = { code = it }, testTag = "smoke_editor")
                    Text("Source length: " + code.length)
                }
            }
        }
        compose.onNodeWithTag("smoke_editor").performTextReplacement("print(42)")
        compose.onNodeWithText("Source length: 9").assertExists()
        compose.onNodeWithText("⇥ Tab").performClick()
        compose.onNodeWithText("Source length: 13").assertExists()
    }

    @Test fun projectCategorySelection() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = LearningProgressStore(context, "ui-test-" + UUID.randomUUID())
        compose.setContent {
            PyQuestTheme { BeginnerProjectsScreen(store = store, onBack = {}) }
        }
        compose.onNodeWithText("Beginner").assertIsSelected()
        compose.onNodeWithText("Intermediate").performClick().assertIsSelected()
        compose.onNodeWithText("Student grade manager").assertExists()
        compose.onNodeWithText("Advanced").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("Student records system").assertExists()
    }
}
