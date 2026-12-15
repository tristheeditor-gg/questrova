package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.data.LearningActivity
import com.example.data.LearningProgressStore
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class AccountIsolationTest {
    @Test fun independentAccountsRetainSeparateProgress() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val a = "isolation-test-" + UUID.randomUUID()
        val b = "isolation-test-" + UUID.randomUUID()
        val first = LearningProgressStore(context, a)
        val second = LearningProgressStore(context, b)
        first.pass("lesson", LearningActivity.GUIDED)
        first.saveCode("lesson", "print(42)")
        first.saveInput("lesson", "42")
        assertTrue(second.progress("lesson").passed.isEmpty())
        assertEquals("starter", second.code("lesson", "starter"))
        assertEquals("", second.input("lesson", ""))
        second.saveCode("lesson", "print(7)")
        val reopened = LearningProgressStore(context, a)
        assertTrue(LearningActivity.GUIDED in reopened.progress("lesson").passed)
        assertEquals("print(42)", reopened.code("lesson", ""))
        assertEquals("42", reopened.input("lesson", ""))
        assertEquals("print(7)", second.code("lesson", ""))
    }
}
