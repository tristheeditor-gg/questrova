package com.example

import com.example.curriculum.BeginnerProjects
import org.junit.Assert.*
import org.junit.Test

class PythonBeginnerProjectsTest {
    @Test fun catalogHasTenUniqueProjects() {
        val projects = BeginnerProjects.all
        assertEquals(10, projects.size)
        assertEquals(10, projects.map { it.id }.toSet().size)
        assertTrue(projects.all { it.cases.size >= 2 && it.hints.size == 3 })
    }

    @Test fun everyReferenceSolutionPassesAllCases() {
        for (project in BeginnerProjects.all) {
            for (result in BeginnerProjects.verify(project, project.solution)) {
                assertTrue("${project.id}: ${result.error}; expected ${result.case.expected}, actual ${result.output}", result.passed)
            }
        }
    }

    @Test fun hardcodedAnswerCannotPassDifferentInputs() {
        val project = BeginnerProjects.all.first { it.id == "shopping" }
        val checks = BeginnerProjects.verify(project, "print(100)")
        assertTrue(checks.first().passed)
        assertFalse(checks.all { it.passed })
    }

    @Test fun invalidCodeCannotPass() {
        val project = BeginnerProjects.all.first()
        assertTrue(BeginnerProjects.verify(project, "print(").none { it.passed })
    }

    @Test fun independentCasesDoNotShareVariables() {
        val project = BeginnerProjects.all.first { it.id == "savings" }
        assertTrue(BeginnerProjects.verify(project, project.solution).all { it.passed })
    }
}
