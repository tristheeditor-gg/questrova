package com.example

import com.example.curriculum.PythonReference
import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonReferenceTest {
    @Test fun catalogIsCompleteAndUnique() {
        assertEquals(37, PythonReference.entries.size)
        assertEquals(10, PythonReference.categories.size)
        assertEquals(37, PythonReference.entries.map { it.id }.toSet().size)
    }
    @Test fun allExamplesRun() {
        for (entry in PythonReference.entries) {
            val result = BeginnerExerciseRunner.execute(entry.code, entry.input)
            assertTrue("${entry.id}: ${result.error}", result.isSuccess)
            assertEquals(entry.id, entry.expected, result.stdout)
        }
    }
    @Test fun allLessonLinksResolve() {
        for (entry in PythonReference.entries) {
            assertNotNull(entry.lessonId, CourseData.lessonById(entry.lessonId))
        }
    }
    @Test fun searchIgnoresCaseAndWhitespace() {
        assertTrue(PythonReference.search("  JSON ").any { it.id == "json" })
        assertEquals(PythonReference.search("JSON"), PythonReference.search("json"))
    }
    @Test fun categoryAndKeywordsCombine() {
        val results = PythonReference.search("append", "Files")
        assertTrue(results.any { it.id == "fileappend" })
        assertTrue(results.all { it.category == "Files" })
    }
    @Test fun emptyAndUnknownQueries() {
        assertEquals(PythonReference.entries, PythonReference.search(""))
        assertTrue(PythonReference.search("xyznonexistentkeyword").isEmpty())
    }
    @Test fun eachEntryProvidesLearningGuidance() {
        for (entry in PythonReference.entries) {
            assertTrue(entry.id, entry.syntax.isNotBlank() && entry.explanation.isNotBlank() && entry.mistake.isNotBlank())
        }
    }
}
