package com.example

import com.example.ui.screens.beginnerErrorTip
import org.junit.Assert.*
import org.junit.Test

class PythonLessonFeedbackTest {
    @Test fun timeoutTipExplainsLoopTermination() {
        assertTrue(beginnerErrorTip("TimeoutError").contains("loop"))
    }

    @Test fun valueErrorTipMentionsProgramInput() {
        assertTrue(beginnerErrorTip("ValueError").contains("Program input"))
    }

    @Test fun divisionByZeroTipExplainsDenominator() {
        assertTrue(beginnerErrorTip("ZeroDivisionError").contains("zero"))
    }

    @Test fun restrictedSyntaxTipExplainsSubset() {
        assertTrue(beginnerErrorTip("ExerciseRestriction").contains("limited Python subset"))
    }

    @Test fun unknownErrorsHaveUsefulFallback() {
        assertTrue(beginnerErrorTip("UnknownError").contains("line"))
    }
}
